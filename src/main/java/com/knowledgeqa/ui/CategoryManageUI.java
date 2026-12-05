package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.CategoryDAO;
import com.knowledgeqa.dao.mysql.ItemDAO;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class CategoryManageUI extends JFrame {
    private CategoryDAO categoryDAO = new CategoryDAO();
    private ItemDAO itemDAO = new ItemDAO();
    private JTree tree;
    private DefaultTreeModel treeModel;
    private DefaultMutableTreeNode rootNode;

    public CategoryManageUI() {
        setTitle("分类管理");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // ========== 按钮面板 ==========
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("新增分类");
        JButton editBtn = new JButton("修改分类");
        JButton deleteBtn = new JButton("删除分类");
        JButton refreshBtn = new JButton("刷新");
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.NORTH);

        // ========== 树形展示（自定义渲染器） ==========
        rootNode = new DefaultMutableTreeNode("全部分类");
        treeModel = new DefaultTreeModel(rootNode);
        tree = new JTree(treeModel);

        // 自定义渲染器，只显示分类名称
        tree.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value,
                    boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
                if (value instanceof DefaultMutableTreeNode) {
                    Object userObj = ((DefaultMutableTreeNode) value).getUserObject();
                    if (userObj instanceof Map) {
                        Map<?, ?> map = (Map<?, ?>) userObj;
                        Object name = map.get("name");
                        if (name != null) {
                            setText(name.toString());
                        }
                    }
                }
                return this;
            }
        });

        add(new JScrollPane(tree), BorderLayout.CENTER);

        // ========== 事件绑定 ==========
        refreshBtn.addActionListener(e -> loadTree());
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteCategory());

        loadTree();
    }

    // ---------- 加载分类树 ----------
    private void loadTree() {
        rootNode.removeAllChildren();
        try {
            List<Map<String, Object>> categories = categoryDAO.findAll();
            for (Map<String, Object> cat : categories) {
                if (cat.get("parent_id") == null) {
                    DefaultMutableTreeNode node = new DefaultMutableTreeNode(cat);
                    rootNode.add(node);
                    addChildren(node, categories, ((Number) cat.get("category_id")).longValue());
                }
            }
            treeModel.reload();
            for (int i = 0; i < tree.getRowCount(); i++) {
                tree.expandRow(i);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载分类失败: " + e.getMessage());
        }
    }

    private void addChildren(DefaultMutableTreeNode parent, List<Map<String, Object>> all, Long parentId) {
        for (Map<String, Object> cat : all) {
            if (cat.get("parent_id") != null && ((Number) cat.get("parent_id")).longValue() == parentId) {
                DefaultMutableTreeNode node = new DefaultMutableTreeNode(cat);
                parent.add(node);
                addChildren(node, all, ((Number) cat.get("category_id")).longValue());
            }
        }
    }

    // ---------- 获取当前选中的分类ID ----------
    private Map<String, Object> getSelectedCategory() {
        TreePath path = tree.getSelectionPath();
        if (path == null) return null;
        Object last = path.getLastPathComponent();
        if (last instanceof DefaultMutableTreeNode) {
            Object userObj = ((DefaultMutableTreeNode) last).getUserObject();
            if (userObj instanceof Map) {
                return (Map<String, Object>) userObj;
            }
        }
        return null;
    }

    // ---------- 新增分类 ----------
    private void showAddDialog() {
        Map<String, Object> parent = getSelectedCategory();
        Long parentId = parent != null ? ((Number) parent.get("category_id")).longValue() : null;
        String parentName = parent != null ? parent.get("name").toString() : "（一级分类）";

        JTextField nameField = new JTextField(10);
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        panel.add(new JLabel("分类名称:"));
        panel.add(nameField);
        panel.add(new JLabel("父分类: " + parentName));

        int result = JOptionPane.showConfirmDialog(this, panel, "新增分类", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "分类名称不能为空");
                return;
            }
            try {
                Long newId = categoryDAO.insert(name, parentId);
                JOptionPane.showMessageDialog(this, "新增成功！分类ID: " + newId);
                loadTree();
                // 选中新增节点
                selectNode(newId);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "新增失败: " + e.getMessage());
            }
        }
    }

    // ---------- 修改分类 ----------
    private void showEditDialog() {
        Map<String, Object> selected = getSelectedCategory();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "请先在树中选中一个分类");
            return;
        }
        Long id = ((Number) selected.get("category_id")).longValue();
        String oldName = selected.get("name").toString();

        JTextField nameField = new JTextField(oldName, 10);
        JPanel panel = new JPanel(new GridLayout(1, 1));
        panel.add(new JLabel("新名称:"));
        panel.add(nameField);

        int result = JOptionPane.showConfirmDialog(this, panel, "修改分类（ID: " + id + "）", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "名称不能为空");
                return;
            }
            try {
                boolean success = categoryDAO.update(id, newName);
                if (success) {
                    JOptionPane.showMessageDialog(this, "修改成功");
                    loadTree();
                    selectNode(id);
                } else {
                    JOptionPane.showMessageDialog(this, "修改失败，请重试");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "修改失败: " + e.getMessage());
            }
        }
    }

    // ---------- 删除分类 ----------
    private void deleteCategory() {
        Map<String, Object> selected = getSelectedCategory();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "请先在树中选中一个分类");
            return;
        }
        Long id = ((Number) selected.get("category_id")).longValue();
        String name = selected.get("name").toString();

        try {
            // 检查是否有子分类
            List<Map<String, Object>> children = categoryDAO.findByParent(id);
            if (!children.isEmpty()) {
                JOptionPane.showMessageDialog(this, "该分类存在 " + children.size() + " 个子分类，无法删除");
                return;
            }
            // 检查是否有问答
            List<Map<String, Object>> items = itemDAO.findByCategory(id);
            if (!items.isEmpty()) {
                JOptionPane.showMessageDialog(this, "该分类下存在 " + items.size() + " 个问答，无法删除");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "确定要删除分类 \"" + name + "\" (ID: " + id + ") 吗？",
                    "确认删除", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = categoryDAO.delete(id);
                if (success) {
                    JOptionPane.showMessageDialog(this, "删除成功");
                    loadTree();
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage());
        }
    }

    // ---------- 选中指定ID的节点 ----------
    private void selectNode(Long id) {
        DefaultMutableTreeNode node = findNode(rootNode, id);
        if (node != null) {
            TreePath path = new TreePath(node.getPath());
            tree.setSelectionPath(path);
            tree.scrollPathToVisible(path);
        }
    }

    private DefaultMutableTreeNode findNode(DefaultMutableTreeNode node, Long id) {
        Object obj = node.getUserObject();
        if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            if (map.get("category_id") != null && ((Number) map.get("category_id")).longValue() == id) {
                return node;
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            DefaultMutableTreeNode child = (DefaultMutableTreeNode) node.getChildAt(i);
            DefaultMutableTreeNode result = findNode(child, id);
            if (result != null) return result;
        }
        return null;
    }
}