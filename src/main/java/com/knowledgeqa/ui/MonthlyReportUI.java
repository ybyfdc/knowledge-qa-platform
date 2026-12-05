package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.OrderDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class MonthlyReportUI extends JFrame {
    private OrderDAO orderDAO = new OrderDAO();
    private DefaultTableModel model;
    private JTextField dateField;

    public MonthlyReportUI() {
        setTitle("月度报表");
        setSize(550, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // 查询条件
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("月份(YYYY-MM):"));
        dateField = new JTextField(8);
        dateField.setText("2026-07");
        topPanel.add(dateField);
        JButton searchBtn = new JButton("查询");
        JButton refreshBtn = new JButton("刷新");
        topPanel.add(searchBtn);
        topPanel.add(refreshBtn);
        add(topPanel, BorderLayout.NORTH);

        // 表格
        String[] columns = {"月份", "活跃用户", "总订单数", "总金额"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 事件
        searchBtn.addActionListener(e -> loadReport(dateField.getText().trim() + "-01"));
        refreshBtn.addActionListener(e -> {
            dateField.setText("2026-07");
            loadReport("2026-07-01");
        });

        loadReport("2026-07-01");
    }

    private void loadReport(String reportDate) {
        model.setRowCount(0);
        try {
            List<Map<String, Object>> results = orderDAO.getMonthlyReport(reportDate);
            for (Map<String, Object> row : results) {
                model.addRow(new Object[]{
                    row.get("month"),
                    row.get("active_users"),
                    row.get("total_orders"),
                    row.get("total_amount")
                });
            }
            if (results.isEmpty()) {
                model.addRow(new Object[]{"无数据", 0, 0, 0.00});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage());
        }
    }
}