package com.knowledgeqa.service;

import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.util.MongoDBUtil;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class RecommendService {
    private static final Logger logger = LoggerFactory.getLogger(RecommendService.class);
    private ItemDAO itemDAO = new ItemDAO();

    /**
     * 基于用户浏览历史推荐问题
     */
    public List<Map<String, Object>> recommendByHistory(String userId, int limit) {
        try {
            // 1. 从MongoDB获取用户浏览历史
            List<Document> history = MongoDBUtil.getDatabase()
                .getCollection("action_logs")
                .find(new Document("user_id", userId))
                .sort(new Document("created_at", -1))
                .limit(20)
                .into(new ArrayList<>());

            if (history.isEmpty()) {
                logger.info("用户 {} 无浏览历史，返回热门问题", userId);
                return getHotItems(limit);
            }

            // 2. 提取浏览过的问题ID
            Set<String> viewedItemIds = history.stream()
                .map(doc -> doc.getString("item_id"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

            if (viewedItemIds.isEmpty()) {
                return getHotItems(limit);
            }

            // 3. 提取浏览过的分类ID（从MySQL查询问题获取分类）
            List<Long> categoryIds = new ArrayList<>();
            for (String itemId : viewedItemIds) {
                try {
                    Map<String, Object> item = itemDAO.findById(Long.parseLong(itemId));
                    if (item != null && item.get("category_id") != null) {
                        categoryIds.add(((Number) item.get("category_id")).longValue());
                    }
                } catch (Exception e) {
                    logger.warn("查询问题失败: {}", itemId);
                }
            }

            // 4. 按分类频率排序
            Map<Long, Integer> categoryFreq = new HashMap<>();
            for (Long catId : categoryIds) {
                categoryFreq.put(catId, categoryFreq.getOrDefault(catId, 0) + 1);
            }

            // 5. 获取推荐（按分类推荐）
            List<Map<String, Object>> recommendations = new ArrayList<>();
            for (Map.Entry<Long, Integer> entry : categoryFreq.entrySet()) {
                Long catId = entry.getKey();
                List<Map<String, Object>> items = itemDAO.findByCategory(catId);
                for (Map<String, Object> item : items) {
                    String itemIdStr = String.valueOf(item.get("item_id"));
                    if (!viewedItemIds.contains(itemIdStr)) {
                        item.put("recommend_score", entry.getValue());
                        recommendations.add(item);
                    }
                }
            }

            // 6. 按推荐分数排序
            recommendations.sort((a, b) -> {
                int scoreA = (int) a.getOrDefault("recommend_score", 0);
                int scoreB = (int) b.getOrDefault("recommend_score", 0);
                return Integer.compare(scoreB, scoreA);
            });

            logger.info("为用户 {} 推荐了 {} 个问题", userId, Math.min(limit, recommendations.size()));
            return recommendations.stream().limit(limit).collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("推荐失败", e);
            return getHotItems(limit);
        }
    }

    /**
     * 热门问题（兜底推荐）
     */
    public List<Map<String, Object>> getHotItems(int limit) {
        try {
            return itemDAO.findByPage(1, limit);
        } catch (Exception e) {
            logger.error("获取热门问题失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 基于相似用户推荐（协同过滤简单版）
     */
    public List<Map<String, Object>> recommendBySimilarUsers(String userId, int limit) {
        try {
            // 1. 获取当前用户浏览的问题
            List<Document> userHistory = MongoDBUtil.getDatabase()
                .getCollection("action_logs")
                .find(new Document("user_id", userId))
                .into(new ArrayList<>());

            Set<String> userViewed = userHistory.stream()
                .map(doc -> doc.getString("item_id"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

            if (userViewed.isEmpty()) {
                return getHotItems(limit);
            }

            // 2. 查找其他用户
            List<Document> allLogs = MongoDBUtil.getDatabase()
                .getCollection("action_logs")
                .find()
                .into(new ArrayList<>());

            Map<String, Set<String>> userItems = new HashMap<>();
            for (Document log : allLogs) {
                String uid = log.getString("user_id");
                String itemId = log.getString("item_id");
                if (uid != null && itemId != null && !uid.equals(userId)) {
                    userItems.computeIfAbsent(uid, k -> new HashSet<>()).add(itemId);
                }
            }

            // 3. 计算相似度
            Map<String, Integer> similarity = new HashMap<>();
            for (Map.Entry<String, Set<String>> entry : userItems.entrySet()) {
                String otherUserId = entry.getKey();
                Set<String> otherViewed = entry.getValue();
                int common = 0;
                for (String itemId : userViewed) {
                    if (otherViewed.contains(itemId)) {
                        common++;
                    }
                }
                if (common > 0) {
                    similarity.put(otherUserId, common);
                }
            }

            // 4. 排序相似用户
            List<Map.Entry<String, Integer>> sorted = new ArrayList<>(similarity.entrySet());
            sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

            if (sorted.isEmpty()) {
                return getHotItems(limit);
            }

            // 5. 从相似用户浏览记录中推荐
            Set<String> recommended = new HashSet<>();
            List<Map<String, Object>> results = new ArrayList<>();

            for (Map.Entry<String, Integer> entry : sorted) {
                String otherUserId = entry.getKey();
                List<Document> otherLogs = MongoDBUtil.getDatabase()
                    .getCollection("action_logs")
                    .find(new Document("user_id", otherUserId))
                    .sort(new Document("created_at", -1))
                    .limit(10)
                    .into(new ArrayList<>());

                for (Document log : otherLogs) {
                    String itemId = log.getString("item_id");
                    if (itemId != null && !userViewed.contains(itemId) && !recommended.contains(itemId)) {
                        try {
                            Map<String, Object> item = itemDAO.findById(Long.parseLong(itemId));
                            if (item != null) {
                                item.put("recommend_score", entry.getValue());
                                results.add(item);
                                recommended.add(itemId);
                            }
                        } catch (Exception e) {
                            // ignore
                        }
                    }
                }
                if (results.size() >= limit) break;
            }

            return results.stream().limit(limit).collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("协同过滤推荐失败", e);
            return getHotItems(limit);
        }
    }
}