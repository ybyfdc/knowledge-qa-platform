package com.knowledgeqa.ui;

import com.knowledgeqa.model.User;
import com.knowledgeqa.service.UserService;

import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserService userService = new UserService();

    public LoginUI() {
        setTitle("知识问答平台 - 登录");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("知识问答平台");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("用户名:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("密码:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        JButton loginBtn = new JButton("登录");
        JButton registerBtn = new JButton("注册");
        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> openRegister());

        getRootPane().setDefaultButton(loginBtn);
        add(panel);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入账号");
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入登录密码");
            return;
        }

        try {
            User user = userService.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "账号或密码错误");
                return;
            }

            JOptionPane.showMessageDialog(this, "登录成功！欢迎 " + user.getUsername());
            new MainUI(user).setVisible(true);
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "登录失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openRegister() {
        new RegisterUI().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
    }
}
