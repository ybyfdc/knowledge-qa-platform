package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mongo.CommentDAO;
import com.knowledgeqa.dao.mysql.ItemDAO;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class CommentViewUI extends JFrame {
    private CommentDAO commentDAO = new CommentDAO();
    private ItemDAO itemDAO = new ItemDAO();

    private JComboBox<String> itemCombo;

    public CommentViewUI() {
        setTitle("查看评论");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("选择问题:"));
        itemCombo = new JComboBox<>();
        loadItems();
        topPanel.add(itemCombo);
        JButton viewBtn = new JButton("查看评论");
        topPanel.add(viewBtn);
        JButton avgBtn = new JButton("平均评分");
        topPanel.add(avgBtn);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"用户ID", "评分", "内容", "标签", "时间"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        viewBtn.addActionListener(e -> loadComments(model));
        avgBtn.addActionListener(e -> showAvgRating());

        // 默认加载第一个
        if (itemCombo.getItemCount() > 0) {
            viewBtn.doClick();
        }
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

    private void loadComments(DefaultTableModel model) {
        model.setRowCount(0);
        String selected = (String) itemCombo.getSelectedItem();
        if (selected == null || selected.startsWith("暂无") || selected.startsWith("加载")) {
            return;
        }

        try {
            String itemId = selected.split(" - ")[0];
            List<Document> comments = commentDAO.findByItem(itemId, 50);
            for (Document doc : comments) {
                model.addRow(new Object[]{
                    doc.getString("user_id"),
                    doc.getInteger("rating"),
                    doc.getString("content"),
                    doc.getList("tags", String.class),
                    doc.getDate("created_at")
                });
            }
            if (comments.isEmpty()) {
                JOptionPane.showMessageDialog(this, "暂无评论");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage());
        }
    }

    private void showAvgRating() {
        String selected = (String) itemCombo.getSelectedItem();
        if (selected == null || selected.startsWith("暂无") || selected.startsWith("加载")) {
            return;
        }

        try {
            String itemId = selected.split(" - ")[0];
            double avg = commentDAO.getAverageRating(itemId);
            long count = commentDAO.countByItem(itemId);
            JOptionPane.showMessageDialog(this, "评论数: " + count + "\n平均评分: " + avg);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage());
        }
    }
}