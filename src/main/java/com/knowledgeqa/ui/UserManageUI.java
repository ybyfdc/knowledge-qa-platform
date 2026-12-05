package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mysql.UserDAO;
import com.knowledgeqa.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManageUI extends JFrame {
    private UserDAO userDAO = new UserDAO();
    private DefaultTableModel model;
    private JTable table;

    public UserManageUI() {
        setTitle("用户管理");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("添加用户");
        JButton editBtn = new JButton("修改用户");
        JButton deleteBtn = new JButton("删除用户");
        JButton refreshBtn = new JButton("一键刷新");
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.NORTH);

        // 表格
        String[] columns = {"用户ID", "用户名", "角色", "状态"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 事件
        refreshBtn.addActionListener(e -> loadUsers());
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteUser());

        loadUsers();
    }

    private void loadUsers() {
        model.setRowCount(0);
        try {
            List<User> users = userDAO.findAll(1, 100);
            for (User u : users) {
                model.addRow(new Object[]{
                    u.getUserId(),
                    u.getUsername(),
                    u.getRole(),
                    u.getStatus() == 1 ? "启用" : "禁用"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载失败: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        JTextField usernameField = new JTextField(10);
        JPasswordField passwordField = new JPasswordField(10);
        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(new JLabel("用户名:"));
        panel.add(usernameField);
        panel.add(new JLabel("密码:"));
        panel.add(passwordField);
        int result = JOptionPane.showConfirmDialog(this, panel, "添加用户", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写完整信息");
                return;
            }
            try {
                Long userId = userDAO.register(username, password);
                JOptionPane.showMessageDialog(this, "添加成功！用户ID: " + userId);
                loadUsers();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "添加失败: " + e.getMessage());
            }
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录");
            return;
        }
        Long userId = (Long) model.getValueAt(row, 0);
        String currentStatus = (String) model.getValueAt(row, 5);

        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"启用", "禁用"});
        statusCombo.setSelectedItem(currentStatus);
        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.add(new JLabel("状态:"));
        panel.add(statusCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "修改用户状态", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            int status = "启用".equals(statusCombo.getSelectedItem()) ? 1 : 0;
            try {
                User user = userDAO.findById(userId);
                if (user != null) {
                    user.setStatus(status);
                    userDAO.update(user);
                    JOptionPane.showMessageDialog(this, "修改成功");
                    loadUsers();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "修改失败: " + e.getMessage());
            }
        }
    }

    private void deleteUser() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录");
            return;
        }
        Long userId = (Long) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该用户吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                userDAO.delete(userId);
                JOptionPane.showMessageDialog(this, "删除成功");
                loadUsers();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage());
            }
        }
    }
}