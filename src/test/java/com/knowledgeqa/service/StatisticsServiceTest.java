package com.knowledgeqa.service;

import org.bson.Document;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class StatisticsServiceTest {

    private static StatisticsService statsService = new StatisticsService();

    @Test
    @Order(1)
    void testGetHotItems() {
        List<Map<String, Object>> results = statsService.getHotItems(5);
        assertNotNull(results);
        System.out.println("✅ 热门排行查询成功，返回 " + results.size() + " 条");
        for (Map<String, Object> row : results) {
            System.out.println("  " + row.get("title") + " - " + row.get("viewCount") + "次");
        }
    }

    @Test
    @Order(2)
    void testGetUserStats() {
        // 修改：接收 List<Map<String, Object>>
        List<Map<String, Object>> results = statsService.getUserStats();
        assertNotNull(results);
        System.out.println("✅ 用户行为统计成功，返回 " + results.size() + " 条");
        for (Map<String, Object> row : results) {
            System.out.println("  用户: " + row.get("user_id") + " - 浏览量: " + row.get("viewCount"));
        }
    }

    @Test
    @Order(3)
    void testGetAuditLog() {
        List<Document> results = statsService.getAuditLog("5", 5);
        assertNotNull(results);
        System.out.println("✅ 操作审计查询成功，返回 " + results.size() + " 条");
    }

    @Test
    @Order(4)
    void testGetCommentAnalysis() {
        List<Document> results = statsService.getCommentAnalysis();
        assertNotNull(results);
        System.out.println("✅ 评论分析成功，返回 " + results.size() + " 条");
    }

    @Test
    @Order(5)
    void testGetDailyStats() {
        List<Document> results = statsService.getDailyStats(7);
        assertNotNull(results);
        System.out.println("✅ 每日统计成功，返回 " + results.size() + " 天数据");
    }
}