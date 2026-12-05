package com.knowledgeqa;

import com.knowledgeqa.dao.mongo.LogDAO;
import com.knowledgeqa.util.MongoDBUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class PerformanceTest {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 压力测试开始 ==========\n");

        // 测试1：批量插入10000条日志
        System.out.println("1. 批量插入10000条日志...");
        long start = System.currentTimeMillis();
        
        LogDAO logDAO = new LogDAO();
        for (int i = 0; i < 10000; i++) {
            logDAO.logAction(
                String.valueOf(i % 10 + 1),
                String.valueOf(i % 100 + 1),
                i % 2 == 0 ? "VIEW" : "CLICK",
                30 + i % 60,
                i % 3 == 0 ? "WEB" : "MOBILE",
                "192.168.1." + (i % 255)
            );
        }
        
        long end = System.currentTimeMillis();
        System.out.println("   ✅ 插入10000条日志耗时: " + (end - start) + "ms");
        
        // 测试2：50并发查询
        System.out.println("\n2. 50并发查询...");
        start = System.currentTimeMillis();
        
        ExecutorService executor = Executors.newFixedThreadPool(50);
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            tasks.add(() -> {
                try {
                    var logs = MongoDBUtil.getDatabase()
                        .getCollection("action_logs")
                        .find()
                        .limit(10)
                        .into(new ArrayList<>());
                } catch (Exception e) {
                    System.err.println("查询失败: " + e.getMessage());
                }
            });
        }
        
        tasks.forEach(executor::submit);
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);
        
        end = System.currentTimeMillis();
        System.out.println("   ✅ 50并发查询耗时: " + (end - start) + "ms");
        
        // 验证
        long count = MongoDBUtil.getDatabase()
            .getCollection("action_logs")
            .countDocuments();
        System.out.println("\n3. 验证: action_logs 当前总数据量: " + count);
        
        System.out.println("\n========== 压力测试完成 ==========");
    }
}