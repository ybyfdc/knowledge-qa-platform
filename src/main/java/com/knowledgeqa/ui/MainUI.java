package com.knowledgeqa.ui;

import com.knowledgeqa.model.User;

import javax.swing.*;
import java.awt.*;

public class MainUI extends JFrame {
    private User currentUser;

    public MainUI(User user) {
        this.currentUser = user;
        setTitle("知识问答平台 - 欢迎 " + user.getUsername());
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ============================================================
        // 菜单栏
        // ============================================================
        JMenuBar menuBar = new JMenuBar();

        // ---------- 1. 用户菜单 ----------
        JMenu userMenu = new JMenu("用户");
        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.addActionListener(e -> logout());
        userMenu.add(logoutItem);

        // ---------- 2. 业务菜单 ----------
        JMenu businessMenu = new JMenu("业务");

        // 问题
        JMenuItem publishItem = new JMenuItem("发布问题");
        JMenuItem queryItem = new JMenuItem("查询问题");
        publishItem.addActionListener(e -> new PublishUI(currentUser).setVisible(true));
        queryItem.addActionListener(e -> new QueryUI(currentUser).setVisible(true));
        businessMenu.add(publishItem);
        businessMenu.add(queryItem);

        businessMenu.addSeparator();

        // 订单
        JMenu orderMenu = new JMenu("订单");
        JMenuItem createOrderItem = new JMenuItem("创建订单");
        JMenuItem queryOrderItem = new JMenuItem("订单查询");
        createOrderItem.addActionListener(e -> new OrderUI(currentUser).setVisible(true));
        queryOrderItem.addActionListener(e -> new OrderQueryUI(currentUser).setVisible(true));
        orderMenu.add(createOrderItem);
        orderMenu.add(queryOrderItem);
        businessMenu.add(orderMenu);

        // 评论
        JMenu commentMenu = new JMenu("评论");
        JMenuItem publishCommentItem = new JMenuItem("发表评论");
        JMenuItem viewCommentItem = new JMenuItem("查看评论");
        publishCommentItem.addActionListener(e -> new CommentUI(currentUser).setVisible(true));
        viewCommentItem.addActionListener(e -> new CommentViewUI().setVisible(true)); // ✅ 无参构造
        commentMenu.add(publishCommentItem);
        commentMenu.add(viewCommentItem);
        businessMenu.add(commentMenu);

        // ---------- 3. 统计菜单 ----------
        JMenu statsMenu = new JMenu("统计");
        JMenuItem hotItem = new JMenuItem("热门排行");
        JMenuItem reportItem = new JMenuItem("用户报告");
        JMenuItem monthlyItem = new JMenuItem("月度报表");
        hotItem.addActionListener(e -> new HotUI().setVisible(true));
        reportItem.addActionListener(e -> new ReportUI().setVisible(true));
        monthlyItem.addActionListener(e -> new MonthlyReportUI().setVisible(true));
        statsMenu.add(hotItem);
        statsMenu.add(reportItem);
        statsMenu.add(monthlyItem);

        // ---------- 4. 管理菜单（仅管理员可见） ----------
        JMenu adminMenu = new JMenu("管理");

        JMenuItem userManageItem = new JMenuItem("用户管理");
        JMenuItem categoryManageItem = new JMenuItem("分类管理");
        JMenuItem systemLogItem = new JMenuItem("系统日志");
        JMenuItem poolMonitorItem = new JMenuItem("连接池监控");
        JMenuItem userStatsItem = new JMenuItem("用户统计");
        JMenuItem auditItem = new JMenuItem("行为审计");

        userManageItem.addActionListener(e -> new UserManageUI().setVisible(true));
        categoryManageItem.addActionListener(e -> new CategoryManageUI().setVisible(true));
        systemLogItem.addActionListener(e -> new SystemLogUI().setVisible(true));
        poolMonitorItem.addActionListener(e -> new PoolMonitorUI().setVisible(true));
        userStatsItem.addActionListener(e -> new UserStatsUI().setVisible(true));
        auditItem.addActionListener(e -> new UserAuditUI().setVisible(true));

        adminMenu.add(userManageItem);
        adminMenu.add(categoryManageItem);
        adminMenu.add(systemLogItem);
        adminMenu.add(poolMonitorItem);
        adminMenu.add(userStatsItem);
        adminMenu.add(auditItem);

        // ---------- 添加到菜单栏 ----------
        menuBar.add(userMenu);
        menuBar.add(businessMenu);
        menuBar.add(statsMenu);

        if ("ADMIN".equals(user.getRole())) {
            menuBar.add(adminMenu);
        }

        setJMenuBar(menuBar);

        // ============================================================
        // 主面板
        // ============================================================
        JPanel mainPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("欢迎 " + user.getUsername() + "！", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 28));
        mainPanel.add(welcomeLabel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "确定要退出登录吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginUI().setVisible(true);
            dispose();
        }
    }
}