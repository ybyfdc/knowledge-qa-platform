package com.knowledgeqa.ui;

import com.knowledgeqa.util.MySQLDBUtil;
import com.zaxxer.hikari.HikariDataSource;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Method;

public class PoolMonitorUI extends JFrame {
    private JLabel totalLabel;
    private JLabel activeLabel;
    private JLabel idleLabel;
    private JLabel waitingLabel;
    private Timer timer;

    public PoolMonitorUI() {
        setTitle("连接池监控");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("HikariCP 连接池状态");
        title.setFont(new Font("微软雅黑", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        int row = 1;
        gbc.gridy = row++;
        panel.add(new JLabel("总连接数:"), gbc);
        totalLabel = new JLabel("0");
        gbc.gridx = 1;
        panel.add(totalLabel, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("活跃连接:"), gbc);
        activeLabel = new JLabel("0");
        gbc.gridx = 1;
        panel.add(activeLabel, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("空闲连接:"), gbc);
        idleLabel = new JLabel("0");
        gbc.gridx = 1;
        panel.add(idleLabel, gbc);

        gbc.gridy = row++;
        gbc.gridx = 0;
        panel.add(new JLabel("等待线程:"), gbc);
        waitingLabel = new JLabel("0");
        gbc.gridx = 1;
        panel.add(waitingLabel, gbc);

        JButton refreshBtn = new JButton("刷新");
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(refreshBtn, gbc);

        refreshBtn.addActionListener(e -> refresh());

        add(panel);
        refresh();

        timer = new Timer(3000, e -> refresh());
        timer.start();
    }

    private void refresh() {
        try {
            HikariDataSource ds = MySQLDBUtil.getMasterDataSource();
            if (ds != null && !ds.isClosed()) {
                Object pool = ds.getHikariPoolMXBean();
                if (pool != null) {
                    // 使用反射调用方法，避免编译依赖
                    Method getTotal = pool.getClass().getMethod("getTotalConnections");
                    Method getActive = pool.getClass().getMethod("getActiveConnections");
                    Method getIdle = pool.getClass().getMethod("getIdleConnections");
                    Method getWaiting = pool.getClass().getMethod("getThreadsAwaitingConnection");
                    totalLabel.setText(String.valueOf(getTotal.invoke(pool)));
                    activeLabel.setText(String.valueOf(getActive.invoke(pool)));
                    idleLabel.setText(String.valueOf(getIdle.invoke(pool)));
                    waitingLabel.setText(String.valueOf(getWaiting.invoke(pool)));
                } else {
                    totalLabel.setText("池未初始化");
                }
            } else {
                totalLabel.setText("数据源未初始化或已关闭");
            }
        } catch (Exception e) {
            totalLabel.setText("获取失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void dispose() {
        if (timer != null) timer.stop();
        super.dispose();
    }
}