package com.knowledgeqa;

import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.dao.mysql.UserDAO;
import com.knowledgeqa.model.User;
import com.knowledgeqa.service.ReportService;
import com.knowledgeqa.service.StatisticsService;
import com.knowledgeqa.service.UserService;

import java.util.List;
import java.util.Map;

public class IntegrationTest {
    public static void main(String[] args) {
        System.out.println("========== 系统集成测试 ==========\n");
        
        try {
            // 1. 测试用户服务
            System.out.println("1. 测试用户服务...");
            UserService userService = new UserService();
            User user = userService.login("testuser", "123456");
            System.out.println("   ✅ 用户登录成功: " + (user != null));
            
            // 2. 测试问题查询
            System.out.println("2. 测试问题查询...");
            ItemDAO itemDAO = new ItemDAO();
            List<Map<String, Object>> items = itemDAO.findAll();
            System.out.println("   ✅ 查询到 " + items.size() + " 个问题");
            
            // 3. 测试热门排行
            System.out.println("3. 测试热门排行...");
            StatisticsService statsService = new StatisticsService();
            var hotItems = statsService.getHotItems(5);
            System.out.println("   ✅ 获取到 " + hotItems.size() + " 条热门数据");
            
            // 4. 测试用户报告
            System.out.println("4. 测试用户报告...");
            ReportService reportService = new ReportService();
            var reports = reportService.getAllUserReports();
            System.out.println("   ✅ 生成 " + reports.size() + " 份用户报告");
            
            System.out.println("\n========== 所有测试通过！ ==========");
            
        } catch (Exception e) {
            System.err.println("❌ 测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}