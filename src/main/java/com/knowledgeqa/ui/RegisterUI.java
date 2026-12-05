package com.knowledgeqa.ui;

import com.knowledgeqa.service.UserService;

import javax.swing.*;
import java.awt.*;

public class RegisterUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private UserService userService = new UserService();

    public RegisterUI() {
        setTitle("知识问答平台 - 注册");
        setSize(400, 310);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        int row = 1;

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("用户名:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("密码:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("确认密码:"), gbc);
        confirmField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(confirmField, gbc);

        JButton registerBtn = new JButton("注册");
        JButton backBtn = new JButton("返回登录");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.add(registerBtn);
        buttonPanel.add(backBtn);

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        registerBtn.addActionListener(e -> register());
        backBtn.addActionListener(e -> {
            new LoginUI().setVisible(true);
            dispose();
        });

        add(panel);
    }

    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写完整信息");
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "两次密码输入不一致");
            return;
        }

        try {
            Long userId = userService.register(username, password);
            JOptionPane.showMessageDialog(this, "注册成功！用户ID: " + userId);
            new LoginUI().setVisible(true);
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "注册失败: " + e.getMessage());
        }
    }
}