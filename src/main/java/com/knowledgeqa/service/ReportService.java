package com.knowledgeqa.service;

import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.dao.mysql.OrderDAO;
import com.knowledgeqa.dao.mysql.UserDAO;
import com.knowledgeqa.dto.ReportDTO;
import com.knowledgeqa.model.User;
import com.knowledgeqa.util.MongoDBUtil;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService {
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private UserDAO userDAO = new UserDAO();
    private ItemDAO itemDAO = new ItemDAO();
    private OrderDAO orderDAO = new OrderDAO();

    /**
     * 跨数据库联查：获取用户完整报告
     * MySQL：用户信息 + 问题数 + 订单数
     * MongoDB：浏览量 + 评论数 + 平均评分 + 最近行为
     */
    public ReportDTO getUserReport(Long userId) throws SQLException {
        ReportDTO dto = new ReportDTO();

        // 1. 从 MySQL 查询用户基本信息
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + userId);
        }
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());

        // 2. 从 MySQL 查询用户发布的问题数
        List<Map<String, Object>> userItems = itemDAO.findByUser(userId);
        dto.setQuestionCount(userItems.size());

        // 3. 从 MySQL 查询订单统计
        List<Map<String, Object>> orders = orderDAO.findByUser(userId);
        dto.setOrderCount(orders.size());
        BigDecimal total = orders.stream()
            .map(o -> (BigDecimal) o.get("amount"))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalAmount(total);

        // 4. 从 MongoDB 查询用户行为统计
        String userIdStr = String.valueOf(userId);

        // 4a. 浏览量统计
        long viewCount = MongoDBUtil.getDatabase()
            .getCollection("action_logs")
            .countDocuments(new Document("user_id", userIdStr));
        dto.setViewCount(viewCount);

        // 4b. 评论统计
        long commentCount = MongoDBUtil.getDatabase()
            .getCollection("comments")
            .countDocuments(new Document("user_id", userIdStr));
        dto.setCommentCount(commentCount);

        // 4c. 平均评分
        List<Document> ratingResult = MongoDBUtil.getDatabase()
            .getCollection("comments")
            .aggregate(Arrays.asList(
                new Document("$match", new Document("user_id", userIdStr)),
                new Document("$group", new Document("_id", null)
                    .append("avgRating", new Document("$avg", "$rating")))
            ))
            .into(new ArrayList<>());
        
        if (!ratingResult.isEmpty()) {
            dto.setAvgRating(ratingResult.get(0).getDouble("avgRating"));
        } else {
            dto.setAvgRating(0.0);
        }

        // 4d. 最近5条行为
        List<Document> recentActions = MongoDBUtil.getDatabase()
            .getCollection("action_logs")
            .find(new Document("user_id", userIdStr))
            .sort(new Document("created_at", -1))
            .limit(5)
            .into(new ArrayList<>());
        
        List<Map<String, Object>> actions = recentActions.stream()
            .map(doc -> {
                Map<String, Object> map = new HashMap<>();
                map.put("action_type", doc.getString("action_type"));
                map.put("item_id", doc.getString("item_id"));
                map.put("created_at", doc.getDate("created_at"));
                return map;
            })
            .collect(Collectors.toList());
        dto.setRecentActions(actions);

        logger.info("用户报告生成成功: {}", userId);
        return dto;
    }

    /**
     * 获取所有用户报告列表
     */
    public List<ReportDTO> getAllUserReports() throws SQLException {
        List<ReportDTO> reports = new ArrayList<>();
        List<User> users = userDAO.findAll(1, 100);
        for (User user : users) {
            try {
                reports.add(getUserReport(user.getUserId()));
            } catch (Exception e) {
                logger.warn("生成用户 {} 报告失败: {}", user.getUserId(), e.getMessage());
            }
        }
        logger.info("生成 {} 份用户报告", reports.size());
        return reports;
    }

    /**
     * 跨数据库联查：问题详情（MySQL + MongoDB）
     */
    public Map<String, Object> getItemDetail(Long itemId) throws SQLException {
        Map<String, Object> result = new HashMap<>();

        // 1. MySQL 查询问题基础信息
        Map<String, Object> item = itemDAO.findById(itemId);
        if (item == null) {
            throw new RuntimeException("问题不存在: " + itemId);
        }
        result.put("item", item);

        // 2. MySQL 查询作者信息
        Long userId = ((Number) item.get("user_id")).longValue();
        User user = userDAO.findById(userId);
        if (user != null) {
            result.put("author", Map.of(
                "user_id", user.getUserId(),
                "username", user.getUsername()
            ));
        }

        // 3. MongoDB 查询详情
        Document detail = MongoDBUtil.getDatabase()
            .getCollection("item_details")
            .find(new Document("item_id", String.valueOf(itemId)))
            .first();
        result.put("detail", detail);

        // 4. MongoDB 查询评论
        List<Document> comments = MongoDBUtil.getDatabase()
            .getCollection("comments")
            .find(new Document("item_id", String.valueOf(itemId)))
            .sort(new Document("created_at", -1))
            .limit(10)
            .into(new ArrayList<>());
        result.put("comments", comments);

        // 5. MongoDB 查询浏览量
        long viewCount = MongoDBUtil.getDatabase()
            .getCollection("action_logs")
            .countDocuments(new Document("item_id", String.valueOf(itemId)));
        result.put("viewCount", viewCount);

        logger.info("问题详情查询成功: {}", itemId);
        return result;
    }
}