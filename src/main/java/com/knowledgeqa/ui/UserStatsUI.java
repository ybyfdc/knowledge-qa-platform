package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.UserDAO;
import com.knowledgeqa.model.User;
import com.knowledgeqa.service.StatisticsService;
import com.knowledgeqa.util.MongoDBUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class UserStatsUI extends JFrame {
    private UserDAO userDAO = new UserDAO();
    private StatisticsService statsService = new StatisticsService();

    private JLabel totalLabel, adminLabel, userLabel, activeLabel;
    private JComboBox<String> sortCombo;
    private JTextArea resultArea;

    public UserStatsUI() {
        setTitle("用户整体统计");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // 统计概览
        JPanel statsPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("统计概览"));
        statsPanel.add(new JLabel("总用户:"));
        totalLabel = new JLabel("0");
        statsPanel.add(totalLabel);
        statsPanel.add(new JLabel("管理员:"));
        adminLabel = new JLabel("0");
        statsPanel.add(adminLabel);
        statsPanel.add(new JLabel("普通用户:"));
        userLabel = new JLabel("0");
        statsPanel.add(userLabel);
        statsPanel.add(new JLabel("活跃用户:"));
        activeLabel = new JLabel("0");
        statsPanel.add(activeLabel);
        add(statsPanel, BorderLayout.NORTH);

        // 排序面板
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortPanel.add(new JLabel("排序方式:"));
        sortCombo = new JComboBox<>(new String[]{"注册时间升序", "注册时间降序"});
        JButton refreshBtn = new JButton("刷新");
        JButton loadMongoBtn = new JButton("加载行为统计");
        sortPanel.add(sortCombo);
        sortPanel.add(refreshBtn);
        sortPanel.add(loadMongoBtn);
        add(sortPanel, BorderLayout.CENTER);

        // 显示区域
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("宋体", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setPreferredSize(new Dimension(580, 300));
        add(scrollPane, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> loadStats());
        loadMongoBtn.addActionListener(e -> loadMongoStats());

        loadStats();
    }

    private void loadStats() {
        try {
            List<User> users = userDAO.findAll(1, 1000);
            long total = users.size();
            long adminCount = users.stream().filter(u -> "ADMIN".equals(u.getRole())).count();
            long userCount = total - adminCount;

            // 活跃用户（有登录日志）— 修正 distinct 类型为 String.class
            List<String> activeUserIds = MongoDBUtil.getDatabase()
                .getCollection("system_logs")
                .distinct("user_id", String.class)
                .into(new java.util.ArrayList<>());
            long activeCount = activeUserIds.size();

            totalLabel.setText(String.valueOf(total));
            adminLabel.setText(String.valueOf(adminCount));
            userLabel.setText(String.valueOf(userCount));
            activeLabel.setText(String.valueOf(activeCount));

            boolean asc = "注册时间升序".equals(sortCombo.getSelectedItem());
            users.sort((a, b) -> asc ?
                a.getCreatedAt().compareTo(b.getCreatedAt()) :
                b.getCreatedAt().compareTo(a.getCreatedAt()));

            StringBuilder sb = new StringBuilder();
            sb.append("===== 用户列表 (").append(asc ? "升序" : "降序").append(") =====\n\n");
            for (User u : users) {
                sb.append("ID: ").append(u.getUserId())
                  .append(" | ").append(u.getUsername())
                  .append(" | ").append(u.getRole())
                  .append(" | 注册: ").append(u.getCreatedAt())
                  .append("\n");
            }
            resultArea.setText(sb.toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadMongoStats() {
        try {
            List<Map<String, Object>> stats = statsService.getUserStats();
            StringBuilder sb = new StringBuilder();
            sb.append("===== MongoDB 行为统计 =====\n\n");
            if (stats.isEmpty()) {
                sb.append("暂无行为数据\n");
            } else {
                sb.append("用户ID\t浏览量\n");
                for (Map<String, Object> row : stats) {
                    sb.append(row.get("user_id")).append("\t")
                      .append(row.get("viewCount")).append("\n");
                }
            }
            resultArea.setText(sb.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载行为统计失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}