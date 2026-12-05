package com.knowledgeqa.ui;

import com.knowledgeqa.util.MongoDBUtil;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SystemLogUI extends JFrame {
    private DefaultTableModel model;
    private JTextField userField;
    private JTextField typeField;

    public SystemLogUI() {
        setTitle("系统日志管理");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // 查询条件
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("用户ID:"));
        userField = new JTextField(8);
        topPanel.add(userField);
        topPanel.add(new JLabel("操作类型:"));
        typeField = new JTextField(8);
        topPanel.add(typeField);
        JButton searchBtn = new JButton("查询");
        JButton refreshBtn = new JButton("刷新");
        topPanel.add(searchBtn);
        topPanel.add(refreshBtn);
        add(topPanel, BorderLayout.NORTH);

        // 表格
        String[] columns = {"用户ID", "日志类型", "日志级别", "消息", "时间"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 事件
        refreshBtn.addActionListener(e -> loadLogs(null, null));
        searchBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String type = typeField.getText().trim();
            loadLogs(user.isEmpty() ? null : user, type.isEmpty() ? null : type);
        });

        loadLogs(null, null);
    }

    private void loadLogs(String userId, String logType) {
        model.setRowCount(0);
        try {
            Document filter = new Document();
            if (userId != null) {
                filter.append("user_id", userId);
            }
            if (logType != null) {
                filter.append("log_type", logType);
            }
            List<Document> logs = MongoDBUtil.getDatabase()
                .getCollection("system_logs")
                .find(filter)
                .sort(new Document("timestamp", -1))
                .limit(50)
                .into(new java.util.ArrayList<>());

            for (Document log : logs) {
                model.addRow(new Object[]{
                    log.getString("user_id"),
                    log.getString("log_type"),
                    log.getString("log_level"),
                    log.getString("message"),
                    log.getDate("timestamp")
                });
            }
            if (logs.isEmpty()) {
                model.addRow(new Object[]{"暂无数据", "", "", "", ""});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage());
        }
    }
}