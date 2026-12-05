package com.knowledgeqa.ui;

import com.knowledgeqa.dto.ReportDTO;
import com.knowledgeqa.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReportUI extends JFrame {
    private ReportService reportService = new ReportService();
    private JTextArea reportArea;

    public ReportUI() {
        setTitle("用户报告");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("用户统计报告", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("宋体", Font.PLAIN, 14));
        add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("生成报告");
        JPanel btnPanel = new JPanel();
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> generateReport());
        generateReport();
    }

    private void generateReport() {
        reportArea.setText("正在生成报告...\n");
        try {
            List<ReportDTO> reports = reportService.getAllUserReports();
            StringBuilder sb = new StringBuilder();
            sb.append("========== 用户统计报告 ==========\n\n");

            for (ReportDTO dto : reports) {
                sb.append("用户: ").append(dto.getUsername())
                  .append(" (ID: ").append(dto.getUserId()).append(")\n");
                sb.append("  角色: ").append(dto.getRole()).append("\n");
                sb.append("  发布问题数: ").append(dto.getQuestionCount()).append("\n");
                sb.append("  浏览量: ").append(dto.getViewCount()).append("\n");
                sb.append("  评论数: ").append(dto.getCommentCount()).append("\n");
                sb.append("  平均评分: ").append(String.format("%.1f", dto.getAvgRating())).append("\n");
                sb.append("  订单数: ").append(dto.getOrderCount()).append("\n");
                sb.append("  总金额: ").append(dto.getTotalAmount()).append("\n\n");
            }

            sb.append("========== 报告生成完毕 ==========");
            reportArea.setText(sb.toString());

        } catch (Exception e) {
            reportArea.setText("生成报告失败: " + e.getMessage());
        }
    }
}