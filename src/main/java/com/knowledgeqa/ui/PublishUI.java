package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mongo.DetailDAO;
import com.knowledgeqa.dao.mysql.CategoryDAO;
import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.model.User;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class PublishUI extends JFrame {
    private User currentUser;
    private JTextField titleField;
    private JComboBox<String> categoryCombo;
    private JTextArea descArea;
    private JTextField tagsField;
    private JComboBox<String> difficultyCombo;
    private JTextField rewardField;

    private ItemDAO itemDAO = new ItemDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private DetailDAO detailDAO = new DetailDAO();

    public PublishUI(User user) {
        this.currentUser = user;
        setTitle("发布问题");
        setSize(500, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("标题:"), gbc);
        titleField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(titleField, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("分类:"), gbc);
        categoryCombo = new JComboBox<>();
        loadCategories();
        gbc.gridx = 1;
        panel.add(categoryCombo, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("难度:"), gbc);
        difficultyCombo = new JComboBox<>(new String[]{"初级", "中级", "高级"});
        gbc.gridx = 1;
        panel.add(difficultyCombo, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("悬赏金额:"), gbc);
        rewardField = new JTextField("0.00", 10);
        gbc.gridx = 1;
        panel.add(rewardField, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("描述:"), gbc);
        descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descArea);
        gbc.gridx = 1;
        panel.add(scrollPane, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("标签(逗号分隔):"), gbc);
        tagsField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(tagsField, gbc);

        JButton submitBtn = new JButton("发布");
        JButton cancelBtn = new JButton("取消");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.add(submitBtn);
        btnPanel.add(cancelBtn);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        submitBtn.addActionListener(e -> publish());
        cancelBtn.addActionListener(e -> dispose());

        add(panel);
    }

    private void loadCategories() {
        try {
            List<Map<String, Object>> categories = categoryDAO.findAll();
            categoryCombo.addItem("未分类");
            for (Map<String, Object> cat : categories) {
                categoryCombo.addItem(cat.get("name").toString());
            }
        } catch (Exception e) {
            categoryCombo.addItem("未分类");
        }
    }

    private void publish() {
        String title = titleField.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();
        String description = descArea.getText().trim();
        String tags = tagsField.getText().trim();
        String difficulty = (String) difficultyCombo.getSelectedItem();
        String rewardStr = rewardField.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入标题");
            return;
        }

        BigDecimal reward = BigDecimal.ZERO;
        try {
            reward = new BigDecimal(rewardStr);
            if (reward.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "悬赏金额不能为负数");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "悬赏金额格式错误");
            return;
        }

        try {
            Long categoryId = null;
            if (!"未分类".equals(category)) {
                List<Map<String, Object>> cats = categoryDAO.findAll();
                for (Map<String, Object> cat : cats) {
                    if (cat.get("name").toString().equals(category)) {
                        categoryId = ((Number) cat.get("category_id")).longValue();
                        break;
                    }
                }
            }

            Long itemId = itemDAO.insert(title, categoryId, currentUser.getUserId(), 1, reward);

            List<String> tagList = tags.isEmpty() ? List.of() : List.of(tags.split(","));
            detailDAO.save(String.valueOf(itemId), description, List.of(), "zh-CN", difficulty, tagList);

            JOptionPane.showMessageDialog(this, "发布成功！问题ID: " + itemId);
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "发布失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}