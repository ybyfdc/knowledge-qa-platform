package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.OrderDAO;
import com.knowledgeqa.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class OrderQueryUI extends JFrame {
    private User currentUser;
    private OrderDAO orderDAO = new OrderDAO();
    private DefaultTableModel model;
    private JComboBox<String> statusCombo;
    private JTextField startDateField;
    private JTextField endDateField;

    public OrderQueryUI(User user) {
        this.currentUser = user;
        setTitle("订单查询");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // 查询条件面板
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        topPanel.add(new JLabel("状态:"));
        statusCombo = new JComboBox<>(new String[]{"全部", "待支付", "已支付", "已取消"});
        topPanel.add(statusCombo);
        
        topPanel.add(new JLabel("开始时间:"));
        startDateField = new JTextField(10);
        startDateField.setToolTipText("格式: 2026-07-01");
        topPanel.add(startDateField);
        
        topPanel.add(new JLabel("结束时间:"));
        endDateField = new JTextField(10);
        endDateField.setToolTipText("格式: 2026-07-09");
        topPanel.add(endDateField);
        
        JButton searchBtn = new JButton("查询");
        JButton refreshBtn = new JButton("刷新");
        JButton statsBtn = new JButton("统计总金额");
        topPanel.add(searchBtn);
        topPanel.add(refreshBtn);
        topPanel.add(statsBtn);
        
        add(topPanel, BorderLayout.NORTH);

        // 表格
        String[] columns = {"订单ID", "问题ID", "金额", "状态", "创建时间"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 事件
        refreshBtn.addActionListener(e -> loadOrders(null, null, null));
        searchBtn.addActionListener(e -> searchOrders());
        statsBtn.addActionListener(e -> showStats());

        loadOrders(null, null, null);
    }

    private void searchOrders() {
        String statusText = (String) statusCombo.getSelectedItem();
        Integer status = null;
        if (!"全部".equals(statusText)) {
            status = switch (statusText) {
                case "待支付" -> 0;
                case "已支付" -> 1;
                case "已取消" -> 2;
                default -> null;
            };
        }
        
        String startDate = startDateField.getText().trim();
        String endDate = endDateField.getText().trim();
        
        if (startDate.isEmpty()) startDate = null;
        if (endDate.isEmpty()) endDate = null;
        
        loadOrders(status, startDate, endDate);
    }

    private void loadOrders(Integer status, String startDate, String endDate) {
        model.setRowCount(0);
        try {
            List<Map<String, Object>> orders = orderDAO.findByUser(currentUser.getUserId());
            
            // 状态筛选
            if (status != null) {
                orders = orders.stream()
                    .filter(o -> ((Integer) o.get("status")) == status)
                    .toList();
            }
            
            // 时间筛选
            if (startDate != null) {
                orders = orders.stream()
                    .filter(o -> o.get("created_at") != null)
                    .filter(o -> o.get("created_at").toString().compareTo(startDate) >= 0)
                    .toList();
            }
            if (endDate != null) {
                orders = orders.stream()
                    .filter(o -> o.get("created_at") != null)
                    .filter(o -> o.get("created_at").toString().compareTo(endDate + " 23:59:59") <= 0)
                    .toList();
            }
            
            for (Map<String, Object> order : orders) {
                model.addRow(new Object[]{
                    order.get("order_id"),
                    order.get("item_id"),
                    order.get("amount"),
                    getStatusText((Integer) order.get("status")),
                    order.get("created_at")
                });
            }
            if (orders.isEmpty()) {
                JOptionPane.showMessageDialog(this, "暂无符合条件的订单");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage());
        }
    }

    private void showStats() {
        try {
            List<Map<String, Object>> orders = orderDAO.findByUser(currentUser.getUserId());
            double total = orders.stream()
                .filter(o -> (Integer) o.get("status") == 1)
                .mapToDouble(o -> ((Number) o.get("amount")).doubleValue())
                .sum();
            long count = orders.stream()
                .filter(o -> (Integer) o.get("status") == 1)
                .count();
            JOptionPane.showMessageDialog(this, "已支付订单数: " + count + "\n总付费金额: " + total);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "统计失败: " + e.getMessage());
        }
    }

    private String getStatusText(int status) {
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "已支付";
            case 2 -> "已取消";
            default -> "未知";
        };
    }
}