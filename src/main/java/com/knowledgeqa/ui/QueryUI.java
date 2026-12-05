package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.CategoryDAO;
import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;   // ✅ 新增导入
import java.util.List;
import java.util.Map;

public class QueryUI extends JFrame {
    private ItemDAO itemDAO = new ItemDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private DefaultTableModel model;
    private JTable table;
    private JComboBox<String> categoryCombo;
    private JTextField keywordField;
    private User currentUser;

    public QueryUI(User user) {
        this.currentUser = user;
        setTitle("查询问题");
        setSize(850, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // ========== 顶部：查询条件 ==========
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        keywordField = new JTextField(12);
        JButton searchBtn = new JButton("搜索");
        JButton refreshBtn = new JButton("刷新");

        categoryCombo = new JComboBox<>();
        categoryCombo.addItem("全部分类");
        loadCategories();

        JButton editBtn = new JButton("编辑");
        JButton deleteBtn = new JButton("删除");
        JButton batchOffBtn = new JButton("批量下架");

        searchPanel.add(new JLabel("关键词:"));
        searchPanel.add(keywordField);
        searchPanel.add(new JLabel("分类:"));
        searchPanel.add(categoryCombo);
        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);
        searchPanel.add(editBtn);
        searchPanel.add(deleteBtn);
        searchPanel.add(batchOffBtn);
        add(searchPanel, BorderLayout.NORTH);

        // ========== 中间：表格 ==========
        String[] columns = {"ID", "标题", "分类", "状态", "浏览量", "悬赏", "发布时间"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ========== 事件 ==========
        refreshBtn.addActionListener(e -> loadAll());
        searchBtn.addActionListener(e -> search());
        editBtn.addActionListener(e -> editItem());
        deleteBtn.addActionListener(e -> deleteItem());
        batchOffBtn.addActionListener(e -> batchOffItems());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                if (row != -1 && evt.getClickCount() == 2) {
                    Long itemId = (Long) model.getValueAt(row, 0);
                    new ItemDetailUI(itemId, currentUser).setVisible(true);
                }
            }
        });

        loadAll();
    }

    private void loadCategories() {
        try {
            List<Map<String, Object>> categories = categoryDAO.findAll();
            for (Map<String, Object> cat : categories) {
                categoryCombo.addItem(cat.get("name").toString());
            }
        } catch (Exception e) {
            // ignore
        }
    }

    private void loadAll() {
        try {
            List<Map<String, Object>> items = itemDAO.findAll();
            updateTable(items);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载失败: " + e.getMessage());
        }
    }

    private void search() {
        String keyword = keywordField.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();
        try {
            List<Map<String, Object>> items = itemDAO.findAll();

            if (!keyword.isEmpty()) {
                items = items.stream()
                    .filter(item -> item.get("title").toString().contains(keyword))
                    .toList();
            }

            if (!"全部分类".equals(category) && category != null) {
                List<Map<String, Object>> cats = categoryDAO.findAll();
                Long targetCatId = null;
                for (Map<String, Object> cat : cats) {
                    if (cat.get("name").toString().equals(category)) {
                        targetCatId = ((Number) cat.get("category_id")).longValue();
                        break;
                    }
                }
                if (targetCatId != null) {
                    final Long catId = targetCatId;
                    items = items.stream()
                        .filter(item -> {
                            Object itemCatId = item.get("category_id");
                            return itemCatId != null && ((Number) itemCatId).longValue() == catId;
                        })
                        .toList();
                }
            }

            updateTable(items);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage());
        }
    }

    private void updateTable(List<Map<String, Object>> items) {
        model.setRowCount(0);
        for (Map<String, Object> item : items) {
            String categoryName = "未分类";
            Object catId = item.get("category_id");
            if (catId != null) {
                try {
                    Map<String, Object> cat = categoryDAO.findById(((Number) catId).longValue());
                    if (cat != null) {
                        categoryName = cat.get("name").toString();
                    }
                } catch (Exception e) {
                    // ignore
                }
            }

            BigDecimal reward = item.get("reward") != null ? (BigDecimal) item.get("reward") : BigDecimal.ZERO;

            model.addRow(new Object[]{
                item.get("item_id"),
                item.get("title"),
                categoryName,
                getStatusText((Integer) item.get("status")),
                item.get("views"),
                "¥" + reward.toPlainString(),
                item.get("created_at")
            });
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

    private void editItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录");
            return;
        }
        Long itemId = (Long) model.getValueAt(row, 0);
        new EditItemUI(currentUser, itemId).setVisible(true);
        loadAll();
    }

    private void deleteItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录");
            return;
        }
        Long itemId = (Long) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该问答吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (itemDAO.hasOrders(itemId)) {
                    JOptionPane.showMessageDialog(this, "该问答存在付费订单，无法删除");
                    return;
                }
                boolean result = itemDAO.delete(itemId);
                if (result) {
                    JOptionPane.showMessageDialog(this, "删除成功");
                    loadAll();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage());
            }
        }
    }

    private void batchOffItems() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要下架的问题");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "确定要下架选中的 " + rows.length + " 个问答吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int count = 0;
                for (int row : rows) {
                    Long itemId = (Long) model.getValueAt(row, 0);
                    boolean result = itemDAO.updateStatus(itemId, 3);
                    if (result) count++;
                }
                JOptionPane.showMessageDialog(this, "成功下架 " + count + " 个问答");
                loadAll();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "操作失败: " + e.getMessage());
            }
        }
    }
}