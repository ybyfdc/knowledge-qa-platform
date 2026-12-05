package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mongo.DetailDAO;
import com.knowledgeqa.dao.mysql.CategoryDAO;
import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.model.User;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class EditItemUI extends JFrame {
    private User currentUser;
    private Long itemId;
    private ItemDAO itemDAO = new ItemDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private DetailDAO detailDAO = new DetailDAO();

    private JTextField titleField;
    private JComboBox<String> categoryCombo;
    private JTextArea descArea;
    private JTextField tagsField;
    private JComboBox<String> difficultyCombo;
    private JComboBox<Integer> statusCombo;

    public EditItemUI(User user, Long itemId) {
        this.currentUser = user;
        this.itemId = itemId;
        setTitle("编辑问答");
        setSize(500, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        JLabel titleLabel = new JLabel("编辑问题");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;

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
        panel.add(new JLabel("状态:"), gbc);
        statusCombo = new JComboBox<>(new Integer[]{1, 2, 3});
        statusCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                String text = switch ((Integer) value) {
                    case 1 -> "待回答";
                    case 2 -> "已回答";
                    case 3 -> "已关闭";
                    default -> "未知";
                };
                return super.getListCellRendererComponent(list, text, index, isSelected, cellHasFocus);
            }
        });
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);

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

        JButton saveBtn = new JButton("保存修改");
        JButton cancelBtn = new JButton("取消");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        saveBtn.addActionListener(e -> saveItem());
        cancelBtn.addActionListener(e -> dispose());

        add(panel);
        loadItemData();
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

    private void loadItemData() {
        try {
            Map<String, Object> item = itemDAO.findById(itemId);
            if (item == null) {
                JOptionPane.showMessageDialog(this, "问题不存在");
                dispose();
                return;
            }

            // 检查是否是本人发布
            Long ownerId = ((Number) item.get("user_id")).longValue();
            if (currentUser != null && !ownerId.equals(currentUser.getUserId()) && !"ADMIN".equals(currentUser.getRole())) {
                JOptionPane.showMessageDialog(this, "只能编辑自己发布的问题");
                dispose();
                return;
            }

            titleField.setText(item.get("title").toString());

            // 设置分类
            Object catId = item.get("category_id");
            if (catId != null) {
                String catName = getCategoryName(((Number) catId).longValue());
                categoryCombo.setSelectedItem(catName);
            }

            statusCombo.setSelectedItem((Integer) item.get("status"));

            // 加载MongoDB详情
            Document detail = detailDAO.findByItemId(String.valueOf(itemId));
            if (detail != null) {
                descArea.setText(detail.getString("description"));
                Document metadata = (Document) detail.get("metadata");
                if (metadata != null) {
                    String difficulty = metadata.getString("difficulty");
                    if (difficulty != null) {
                        difficultyCombo.setSelectedItem(difficulty);
                    }
                    List<String> tags = (List<String>) metadata.get("tags");
                    if (tags != null && !tags.isEmpty()) {
                        tagsField.setText(String.join(",", tags));
                    }
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载失败: " + e.getMessage());
        }
    }

    private String getCategoryName(Long catId) {
        try {
            Map<String, Object> cat = categoryDAO.findById(catId);
            if (cat != null) {
                return cat.get("name").toString();
            }
        } catch (Exception e) {
            // ignore
        }
        return "未分类";
    }

    private void saveItem() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入标题");
            return;
        }

        try {
            // 更新MySQL
            String category = (String) categoryCombo.getSelectedItem();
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

            // 更新items表（只更新分类、状态）
            itemDAO.updateStatus(itemId, (Integer) statusCombo.getSelectedItem());

            // 更新MongoDB详情
            String difficulty = (String) difficultyCombo.getSelectedItem();
            String tagsStr = tagsField.getText().trim();
            List<String> tagList = tagsStr.isEmpty() ? List.of() : List.of(tagsStr.split(","));
            detailDAO.update(String.valueOf(itemId), descArea.getText().trim(), List.of(), "zh-CN", difficulty, tagList);

            JOptionPane.showMessageDialog(this, "保存成功！");
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "保存失败: " + e.getMessage());
        }
    }
}