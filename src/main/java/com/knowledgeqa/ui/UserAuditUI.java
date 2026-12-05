package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.util.MongoDBUtil;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class UserAuditUI extends JFrame {
    private ItemDAO itemDAO = new ItemDAO();
    private JTextField userIdField;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextArea resultArea;

    public UserAuditUI() {
        setTitle("用户行为审计");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // ========== 查询条件 ==========
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("用户ID:"));
        userIdField = new JTextField(8);
        topPanel.add(userIdField);
        topPanel.add(new JLabel("开始时间:"));
        startDateField = new JTextField(10);
        startDateField.setToolTipText("格式: 2026-07-01");
        topPanel.add(startDateField);
        topPanel.add(new JLabel("结束时间:"));
        endDateField = new JTextField(10);
        endDateField.setToolTipText("格式: 2026-07-09");
        topPanel.add(endDateField);
        JButton searchBtn = new JButton("查询");
        topPanel.add(searchBtn);
        add(topPanel, BorderLayout.NORTH);

        // ========== 结果显示 ==========
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("宋体", Font.PLAIN, 13));
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // 事件
        searchBtn.addActionListener(e -> search());
    }

    private void search() {
        String userId = userIdField.getText().trim();
        String startDate = startDateField.getText().trim();
        String endDate = endDateField.getText().trim();

        if (userId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户ID");
            return;
        }

        resultArea.setText("正在查询...\n");

        try {
            StringBuilder sb = new StringBuilder();
            sb.append("===== 用户行为审计报告 =====\n");
            sb.append("用户ID: ").append(userId).append("\n");
            sb.append("时间区间: ").append(startDate.isEmpty() ? "全部" : startDate)
              .append(" ~ ").append(endDate.isEmpty() ? "全部" : endDate).append("\n\n");

            // 1. 查询浏览记录
            sb.append("--- 浏览记录 ---\n");
            Document filter = new Document("user_id", userId);
            if (!startDate.isEmpty()) {
                filter.append("created_at", new Document("$gte", java.sql.Date.valueOf(startDate)));
            }
            if (!endDate.isEmpty()) {
                filter.append("created_at", new Document("$lte", java.sql.Date.valueOf(endDate)));
            }
            List<Document> logs = MongoDBUtil.getDatabase()
                .getCollection("action_logs")
                .find(filter)
                .sort(new Document("created_at", -1))
                .limit(20)
                .into(new java.util.ArrayList<>());

            if (logs.isEmpty()) {
                sb.append("  暂无浏览记录\n");
            } else {
                for (Document log : logs) {
                    sb.append("  ").append(log.getString("action_type"))
                      .append(" | 问题ID: ").append(log.getString("item_id"))
                      .append(" | ").append(log.getDate("created_at"))
                      .append("\n");
                }
            }

            // 2. 查询评论记录
            sb.append("\n--- 评论记录 ---\n");
            Document commentFilter = new Document("user_id", userId);
            List<Document> comments = MongoDBUtil.getDatabase()
                .getCollection("comments")
                .find(commentFilter)
                .sort(new Document("created_at", -1))
                .limit(10)
                .into(new java.util.ArrayList<>());

            if (comments.isEmpty()) {
                sb.append("  暂无评论\n");
            } else {
                for (Document comment : comments) {
                    sb.append("  评分: ").append(comment.getInteger("rating"))
                      .append(" | 问题ID: ").append(comment.getString("item_id"))
                      .append(" | ").append(comment.getDate("created_at"))
                      .append("\n");
                    String content = comment.getString("content");
                    if (content != null && content.length() > 30) {
                        content = content.substring(0, 30) + "...";
                    }
                    sb.append("    ").append(content).append("\n");
                }
            }

            // 3. 查询提问记录
            sb.append("\n--- 提问记录 ---\n");
            List<Map<String, Object>> items = itemDAO.findByUser(Long.parseLong(userId));
            if (items.isEmpty()) {
                sb.append("  暂无提问\n");
            } else {
                for (Map<String, Object> item : items) {
                    sb.append("  标题: ").append(item.get("title"))
                      .append(" | 状态: ").append(getStatusText((Integer) item.get("status")))
                      .append(" | ").append(item.get("created_at"))
                      .append("\n");
                }
            }

            sb.append("\n===== 审计报告生成完成 =====");
            resultArea.setText(sb.toString());

        } catch (Exception e) {
            resultArea.setText("查询失败: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage());
        }
    }

    private String getStatusText(int status) {
        return switch (status) {
            case 1 -> "待回答";
            case 2 -> "已回答";
            case 3 -> "已关闭";
            default -> "未知";
        };
    }
}