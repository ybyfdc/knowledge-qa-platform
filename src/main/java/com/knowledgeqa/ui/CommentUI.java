package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mongo.CommentDAO;
import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class CommentUI extends JFrame {
    private User currentUser;
    private CommentDAO commentDAO = new CommentDAO();
    private ItemDAO itemDAO = new ItemDAO();

    private JComboBox<String> itemCombo;
    private JTextArea contentArea;
    private JComboBox<Integer> ratingCombo;
    private JTextField tagsField;

    public CommentUI(User user) {
        this.currentUser = user;
        setTitle("发表评论");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        JLabel titleLabel = new JLabel("发表评论");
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
        panel.add(new JLabel("评分:"), gbc);
        ratingCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        gbc.gridx = 1;
        panel.add(ratingCombo, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("标签(逗号分隔):"), gbc);
        tagsField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(tagsField, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("评论内容:"), gbc);
        contentArea = new JTextArea(4, 15);
        contentArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(contentArea);
        gbc.gridx = 1;
        panel.add(scrollPane, gbc);

        JButton submitBtn = new JButton("发表");
        JButton cancelBtn = new JButton("取消");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.add(submitBtn);
        btnPanel.add(cancelBtn);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        submitBtn.addActionListener(e -> publishComment());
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

    private void publishComment() {
        String selected = (String) itemCombo.getSelectedItem();
        String content = contentArea.getText().trim();
        int rating = (int) ratingCombo.getSelectedItem();
        String tags = tagsField.getText().trim();

        if (selected == null || selected.startsWith("暂无") || selected.startsWith("加载")) {
            JOptionPane.showMessageDialog(this, "请选择有效问题");
            return;
        }

        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入评论内容");
            return;
        }

        try {
            String itemId = selected.split(" - ")[0];
            List<String> tagList = tags.isEmpty() ? List.of() : List.of(tags.split(","));
            commentDAO.insert(String.valueOf(currentUser.getUserId()), itemId, content, rating, tagList);
            JOptionPane.showMessageDialog(this, "评论发表成功！");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "发表失败: " + e.getMessage());
        }
    }
}