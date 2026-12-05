package com.knowledgeqa.ui;

import com.knowledgeqa.service.StatisticsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class HotUI extends JFrame {
    private StatisticsService statsService = new StatisticsService();

    public HotUI() {
        setTitle("热门问题排行");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("热门问题排行榜", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // 列：排名、标题、浏览量
        String[] columns = {"排名", "问题标题", "浏览量"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("刷新");
        JPanel btnPanel = new JPanel();
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> loadData(model));
        loadData(model);
    }

    private void loadData(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            List<Map<String, Object>> results = statsService.getHotItems(10);
            int rank = 1;
            for (Map<String, Object> row : results) {
                model.addRow(new Object[]{
                    rank++,
                    row.get("title"),
                    row.get("viewCount")
                });
            }
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "暂无数据，请先产生浏览记录");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载失败: " + e.getMessage());
        }
    }
}