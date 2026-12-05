package com.knowledgeqa.ui;

import com.knowledgeqa.model.User;
import com.knowledgeqa.service.UserService;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordUI extends JFrame {
    private User currentUser;
    private UserService userService = new UserService();

    private JPasswordField oldPwdField;
    private JPasswordField newPwdField;
    private JPasswordField confirmField;

    public ChangePasswordUI(User user) {
        this.currentUser = user;
        setTitle("修改密码");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        JLabel titleLabel = new JLabel("修改密码");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("当前密码:"), gbc);
        oldPwdField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(oldPwdField, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("新密码:"), gbc);
        newPwdField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(newPwdField, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("确认密码:"), gbc);
        confirmField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(confirmField, gbc);

        JButton saveBtn = new JButton("确认修改");
        JButton cancelBtn = new JButton("取消");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        saveBtn.addActionListener(e -> changePassword());
        cancelBtn.addActionListener(e -> dispose());

        add(panel);
    }

    private void changePassword() {
        String oldPwd = new String(oldPwdField.getPassword());
        String newPwd = new String(newPwdField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (oldPwd.isEmpty() || newPwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "密码不能为空");
            return;
        }

        if (!newPwd.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "两次密码输入不一致");
            return;
        }

        if (newPwd.length() < 6) {
            JOptionPane.showMessageDialog(this, "新密码长度不能少于6位");
            return;
        }

        try {
            boolean result = userService.changePassword(currentUser.getUserId(), oldPwd, newPwd);
            if (result) {
                JOptionPane.showMessageDialog(this, "密码修改成功！请重新登录");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "原密码错误");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "修改失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}