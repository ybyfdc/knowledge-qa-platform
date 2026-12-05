package com.knowledgeqa.service;

import com.knowledgeqa.util.MongoDBUtil;
import com.knowledgeqa.util.MySQLDBUtil;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsService {
    private static final Logger logger = LoggerFactory.getLogger(StatisticsService.class);

    /**
     * 聚合管道1：热门问题排行（按浏览量排序，包含标题）
     */
    public List<Map<String, Object>> getHotItems(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            List<Document> pipeline = Arrays.asList(
                new Document("$match", new Document("action_type", "VIEW")),
                new Document("$group", new Document("_id", "$item_id")
                    .append("viewCount", new Document("$sum", 1))),
                new Document("$sort", new Document("viewCount", -1)),
                new Document("$limit", limit)
            );
            List<Document> docs = new ArrayList<>();
            MongoDBUtil.getDatabase().getCollection("action_logs")
                .aggregate(pipeline).into(docs);

            List<Long> itemIds = new ArrayList<>();
            for (Document doc : docs) {
                String idStr = doc.getString("_id");
                if (idStr != null) {
                    try {
                        itemIds.add(Long.parseLong(idStr));
                    } catch (NumberFormatException ignored) {}
                }
            }

            Map<Long, String> titleMap = new HashMap<>();
            if (!itemIds.isEmpty()) {
                String ids = itemIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                String sql = "SELECT item_id, title FROM items WHERE item_id IN (" + ids + ")";
                try (Connection conn = MySQLDBUtil.getSlaveConnection();
                     PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        titleMap.put(rs.getLong("item_id"), rs.getString("title"));
                    }
                }
            }

            for (Document doc : docs) {
                String idStr = doc.getString("_id");
                if (idStr == null) continue;
                Long itemId = Long.parseLong(idStr);
                Map<String, Object> row = new HashMap<>();
                row.put("item_id", itemId);
                row.put("title", titleMap.getOrDefault(itemId, "已删除"));
                row.put("viewCount", doc.getInteger("viewCount", 0));
                result.add(row);
            }
            logger.info("热门排行查询完成，返回 {} 条", result.size());
        } catch (Exception e) {
            logger.error("获取热门排行失败", e);
        }
        return result;
    }

    /**
     * 聚合管道2：用户行为统计（返回 Map，避免类型问题）
     */
    public List<Map<String, Object>> getUserStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            List<Document> pipeline = Arrays.asList(
                new Document("$group", new Document("_id", "$user_id")
                    .append("viewCount", new Document("$sum", 1))),
                new Document("$sort", new Document("viewCount", -1))
            );
            List<Document> docs = new ArrayList<>();
            MongoDBUtil.getDatabase().getCollection("action_logs")
                .aggregate(pipeline).into(docs);

            for (Document doc : docs) {
                Map<String, Object> row = new HashMap<>();
                Object id = doc.get("_id");
                row.put("user_id", id != null ? id.toString() : "未知");
                row.put("viewCount", doc.getInteger("viewCount", 0));
                result.add(row);
            }
            logger.info("用户行为统计完成，返回 {} 条", result.size());
        } catch (Exception e) {
            logger.error("获取用户行为统计失败", e);
        }
        return result;
    }

    /**
     * 聚合管道3：操作审计
     */
    public List<Document> getAuditLog(String userId, int limit) {
        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("user_id", userId)),
            new Document("$sort", new Document("created_at", -1)),
            new Document("$limit", limit),
            new Document("$lookup", new Document("from", "system_logs")
                .append("localField", "user_id")
                .append("foreignField", "user_id")
                .append("as", "systemLogs"))
        );
        List<Document> results = new ArrayList<>();
        MongoDBUtil.getDatabase().getCollection("action_logs")
            .aggregate(pipeline)
            .into(results);
        logger.info("操作审计完成，返回 {} 条", results.size());
        return results;
    }

    /**
     * 聚合管道4：评论分析
     */
    public List<Document> getCommentAnalysis() {
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$item_id")
                .append("commentCount", new Document("$sum", 1))
                .append("avgRating", new Document("$avg", "$rating"))
                .append("maxRating", new Document("$max", "$rating"))
                .append("minRating", new Document("$min", "$rating"))),
            new Document("$sort", new Document("commentCount", -1)),
            new Document("$project", new Document("item_id", "$_id")
                .append("commentCount", 1)
                .append("avgRating", 1)
                .append("maxRating", 1)
                .append("minRating", 1)
                .append("_id", 0))
        );
        List<Document> results = new ArrayList<>();
        MongoDBUtil.getDatabase().getCollection("comments")
            .aggregate(pipeline)
            .into(results);
        logger.info("评论分析完成，返回 {} 条", results.size());
        return results;
    }

    /**
     * 聚合管道5：每日活跃统计
     */
    public List<Document> getDailyStats(int days) {
        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("created_at",
                new Document("$gte", new Date(System.currentTimeMillis() - days * 24 * 60 * 60 * 1000L)))),
            new Document("$group", new Document("_id",
                new Document("$dateToString", new Document("format", "%Y-%m-%d")
                    .append("date", "$created_at")))
                .append("count", new Document("$sum", 1))
                .append("uniqueUsers", new Document("$addToSet", "$user_id"))),
            new Document("$addFields", new Document("uniqueUserCount",
                new Document("$size", "$uniqueUsers"))),
            new Document("$sort", new Document("_id", 1)),
            new Document("$project", new Document("date", "$_id")
                .append("count", 1)
                .append("uniqueUserCount", 1)
                .append("_id", 0))
        );
        List<Document> results = new ArrayList<>();
        MongoDBUtil.getDatabase().getCollection("action_logs")
            .aggregate(pipeline)
            .into(results);
        logger.info("每日统计完成，返回 {} 天数据", results.size());
        return results;
    }
}