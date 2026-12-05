package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.dao.mysql.OrderDAO;
import com.knowledgeqa.model.User;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class OrderUI extends JFrame {
    private User currentUser;
    private OrderDAO orderDAO = new OrderDAO();
    private ItemDAO itemDAO = new ItemDAO();

    private JComboBox<String> itemCombo;
    private JTextField amountField;

    public OrderUI(User user) {
        this.currentUser = user;
        setTitle("创建订单");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        JLabel titleLabel = new JLabel("创建付费订单");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("选择问题:"), gbc);
        itemCombo = new JComboBox<>();
        loadItems();
        gbc.gridx = 1;
        panel.add(itemCombo, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("金额:"), gbc);
        amountField = new JTextField(10);
        gbc.gridx = 1;
        panel.add(amountField, gbc);

        JButton submitBtn = new JButton("创建订单");
        JButton cancelBtn = new JButton("取消");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.add(submitBtn);
        btnPanel.add(cancelBtn);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        submitBtn.addActionListener(e -> createOrder());
        cancelBtn.addActionListener(e -> dispose());

        add(panel);
    }

    private void loadItems() {
        try {
            List<Map<String, Object>> items = itemDAO.findAll();
            for (Map<String, Object> item : items) {
                itemCombo.addItem(item.get("item_id") + " - " + item.get("title"));
            }
            if (items.isEmpty()) {
                itemCombo.addItem("暂无问题");
            }
        } catch (Exception e) {
            itemCombo.addItem("加载失败");
        }
    }

    private void createOrder() {
        String selected = (String) itemCombo.getSelectedItem();
        String amountStr = amountField.getText().trim();

        if (selected == null || selected.startsWith("暂无") || selected.startsWith("加载")) {
            JOptionPane.showMessageDialog(this, "请选择有效问题");
            return;
        }

        if (amountStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入金额");
            return;
        }

        try {
            Long itemId = Long.parseLong(selected.split(" - ")[0]);
            BigDecimal amount = new BigDecimal(amountStr);

            Long orderId = orderDAO.createOrder(currentUser.getUserId(), itemId, amount);
            JOptionPane.showMessageDialog(this, "订单创建成功！订单ID: " + orderId);
            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "金额格式错误");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "创建失败: " + e.getMessage());
        }
    }
}