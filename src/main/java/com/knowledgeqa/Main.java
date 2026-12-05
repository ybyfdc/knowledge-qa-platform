package com.knowledgeqa;

import com.knowledgeqa.dto.ReportDTO;
import com.knowledgeqa.service.RecommendService;
import com.knowledgeqa.service.ReportService;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try {
            // 1. 测试推荐功能
            System.out.println("=== 1. 基于历史推荐 ===");
            RecommendService recommendService = new RecommendService();
            List<Map<String, Object>> recommendations = recommendService.recommendByHistory("5", 5);
            for (Map<String, Object> item : recommendations) {
                System.out.println("  推荐: " + item.get("title") + " (分数: " + item.get("recommend_score") + ")");
            }

            System.out.println("\n=== 2. 基于相似用户推荐 ===");
            List<Map<String, Object>> similarRecs = recommendService.recommendBySimilarUsers("5", 5);
            for (Map<String, Object> item : similarRecs) {
                System.out.println("  推荐: " + item.get("title"));
            }

            // 2. 测试跨数据库联查
            System.out.println("\n=== 3. 跨数据库联查：用户报告 ===");
            ReportService reportService = new ReportService();
            ReportDTO report = reportService.getUserReport(5L);
            System.out.println("  用户: " + report.getUsername());
            System.out.println("  发布问题数: " + report.getQuestionCount());
            System.out.println("  浏览量: " + report.getViewCount());
            System.out.println("  评论数: " + report.getCommentCount());
            System.out.println("  平均评分: " + report.getAvgRating());
            System.out.println("  订单数: " + report.getOrderCount());
            System.out.println("  总金额: " + report.getTotalAmount());

            System.out.println("\n=== 4. 跨数据库联查：问题详情 ===");
            Map<String, Object> detail = reportService.getItemDetail(9L);
            System.out.println("  标题: " + ((Map) detail.get("item")).get("title"));
            System.out.println("  作者: " + ((Map) detail.get("author")).get("username"));
            System.out.println("  浏览量: " + detail.get("viewCount"));
            System.out.println("  评论数: " + ((List) detail.get("comments")).size());

            System.out.println("\n🎉 所有测试通过！");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}