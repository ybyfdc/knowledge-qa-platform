package com.knowledgeqa.ui;

import com.knowledgeqa.dao.mongo.CommentDAO;
import com.knowledgeqa.dao.mongo.DetailDAO;
import com.knowledgeqa.dao.mysql.CategoryDAO;
import com.knowledgeqa.dao.mysql.ItemDAO;
import com.knowledgeqa.dao.mysql.OrderDAO;
import com.knowledgeqa.model.User;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ItemDetailUI extends JFrame {
    private Long itemId;
    private User currentUser;
    private ItemDAO itemDAO = new ItemDAO();
    private DetailDAO detailDAO = new DetailDAO();
    private CommentDAO commentDAO = new CommentDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private OrderDAO orderDAO = new OrderDAO();

    private DefaultTableModel commentModel;
    private JTable commentTable;
    private List<Document> commentList;

    // 🆕 评论输入组件
    private JComboBox<Integer> ratingCombo;
    private JTextField tagsField;
    private JTextArea commentContentArea;

    public ItemDetailUI(Long itemId, User user) {
        this.itemId = itemId;
        this.currentUser = user;
        setTitle("问题详情 - 评论与打赏");
        setSize(750, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        // ===== 顶部：问题信息 =====
        JPanel infoPanel = buildInfoPanel();
        add(infoPanel, BorderLayout.NORTH);

        // ===== 中间：评论列表 + 发表评论 =====
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        // 评论列表
        JPanel commentListPanel = buildCommentListPanel();
        centerPanel.add(commentListPanel, BorderLayout.CENTER);

        // 🆕 发表评论区域
        JPanel commentInputPanel = buildCommentInputPanel();
        centerPanel.add(commentInputPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // ===== 底部：按钮 =====
        JPanel bottomPanel = buildBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        loadComments();
    }

    private JPanel buildInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("问题信息"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        try {
            Map<String, Object> item = itemDAO.findById(itemId);
            if (item == null) {
                JOptionPane.showMessageDialog(this, "问题不存在");
                dispose();
                return panel;
            }

            // 标题
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 1;
            panel.add(new JLabel("标题:"), gbc);
            JLabel titleLabel = new JLabel(item.get("title").toString());
            titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            gbc.gridx = 1;
            gbc.gridwidth = 3;
            panel.add(titleLabel, gbc);

            // 分类 + 状态
            gbc.gridwidth = 1;
            gbc.gridy = 1;
            gbc.gridx = 0;
            panel.add(new JLabel("分类:"), gbc);
            String categoryName = "未分类";
            Object catId = item.get("category_id");
            if (catId != null) {
                try {
                    Map<String, Object> cat = categoryDAO.findById(((Number) catId).longValue());
                    if (cat != null) categoryName = cat.get("name").toString();
                } catch (Exception ignored) {}
            }
            gbc.gridx = 1;
            panel.add(new JLabel(categoryName), gbc);

            gbc.gridx = 2;
            panel.add(new JLabel("状态:"), gbc);
            String statusText = switch ((Integer) item.get("status")) {
                case 1 -> "待回答";
                case 2 -> "已回答";
                case 3 -> "已关闭";
                default -> "未知";
            };
            gbc.gridx = 3;
            panel.add(new JLabel(statusText), gbc);

            // 浏览量 + 悬赏
            gbc.gridy = 2;
            gbc.gridx = 0;
            panel.add(new JLabel("浏览量:"), gbc);
            gbc.gridx = 1;
            panel.add(new JLabel(String.valueOf(item.get("views"))), gbc);

            gbc.gridx = 2;
            panel.add(new JLabel("悬赏金额:"), gbc);
            BigDecimal reward = item.get("reward") != null ? (BigDecimal) item.get("reward") : BigDecimal.ZERO;
            gbc.gridx = 3;
            panel.add(new JLabel("¥" + reward.toPlainString()), gbc);

            // 发布时间
            gbc.gridy = 3;
            gbc.gridx = 0;
            panel.add(new JLabel("发布时间:"), gbc);
            gbc.gridx = 1;
            gbc.gridwidth = 3;
            panel.add(new JLabel(item.get("created_at") != null ? item.get("created_at").toString() : ""), gbc);

            // 详细描述
            gbc.gridy = 4;
            gbc.gridx = 0;
            gbc.gridwidth = 1;
            panel.add(new JLabel("描述:"), gbc);
            Document detail = detailDAO.findByItemId(String.valueOf(itemId));
            String desc = detail != null ? detail.getString("description") : "暂无描述";
            JTextArea descArea = new JTextArea(desc, 3, 30);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setEditable(false);
            descArea.setBackground(panel.getBackground());
            JScrollPane descScroll = new JScrollPane(descArea);
            descScroll.setPreferredSize(new Dimension(500, 60));
            gbc.gridx = 1;
            gbc.gridwidth = 3;
            gbc.fill = GridBagConstraints.BOTH;
            panel.add(descScroll, gbc);

            // 难度 + 标签
            gbc.gridwidth = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridy = 5;
            gbc.gridx = 0;
            panel.add(new JLabel("难度:"), gbc);
            String difficulty = "未设置";
            if (detail != null && detail.get("metadata") != null) {
                Document metadata = (Document) detail.get("metadata");
                if (metadata != null && metadata.getString("difficulty") != null) {
                    difficulty = metadata.getString("difficulty");
                }
            }
            gbc.gridx = 1;
            panel.add(new JLabel(difficulty), gbc);

            gbc.gridx = 2;
            panel.add(new JLabel("标签:"), gbc);
            String tagsStr = "";
            if (detail != null && detail.get("metadata") != null) {
                Document metadata = (Document) detail.get("metadata");
                if (metadata != null && metadata.getList("tags", String.class) != null) {
                    tagsStr = String.join(", ", metadata.getList("tags", String.class));
                }
            }
            gbc.gridx = 3;
            panel.add(new JLabel(tagsStr.isEmpty() ? "无" : tagsStr), gbc);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载问题信息失败: " + e.getMessage());
            e.printStackTrace();
        }
        return panel;
    }

    private JPanel buildCommentListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("评论列表（双击评论可采纳打赏）"));

        String[] columns = {"用户", "评分", "内容", "标签", "时间", "采纳状态"};
        commentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        commentTable = new JTable(commentModel);
        commentTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        commentTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        commentTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        commentTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        commentTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        commentTable.getColumnModel().getColumn(5).setPreferredWidth(80);

        commentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = commentTable.getSelectedRow();
                if (row != -1 && evt.getClickCount() == 2) {
                    adoptComment(row);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(commentTable);
        scrollPane.setPreferredSize(new Dimension(700, 200));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // 🆕 发表评论输入区域
    private JPanel buildCommentInputPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("发表评论"));

        // 输入行：评分 + 标签
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputRow.add(new JLabel("评分:"));
        ratingCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        ratingCombo.setPreferredSize(new Dimension(60, 25));
        inputRow.add(ratingCombo);
        inputRow.add(new JLabel("标签(逗号分隔):"));
        tagsField = new JTextField(15);
        inputRow.add(tagsField);
        panel.add(inputRow, BorderLayout.NORTH);

        // 内容行
        JPanel contentRow = new JPanel(new BorderLayout(5, 5));
        commentContentArea = new JTextArea(3, 40);
        commentContentArea.setLineWrap(true);
        commentContentArea.setWrapStyleWord(true);
        contentRow.add(new JScrollPane(commentContentArea), BorderLayout.CENTER);

        JButton submitCommentBtn = new JButton("发表评论");
        submitCommentBtn.addActionListener(e -> publishComment());
        contentRow.add(submitCommentBtn, BorderLayout.EAST);

        panel.add(contentRow, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel();
        JButton closeBtn = new JButton("关闭");
        JButton adoptBtn = new JButton("采纳选中评论");
        panel.add(adoptBtn);
        panel.add(closeBtn);

        try {
            Map<String, Object> item = itemDAO.findById(itemId);
            Long ownerId = ((Number) item.get("user_id")).longValue();
            if (currentUser == null || !currentUser.getUserId().equals(ownerId)) {
                adoptBtn.setVisible(false);
            }
        } catch (Exception e) {
            adoptBtn.setVisible(false);
        }

        adoptBtn.addActionListener(e -> {
            int row = commentTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先在评论列表中选择一条评论");
                return;
            }
            adoptComment(row);
        });

        closeBtn.addActionListener(e -> dispose());
        return panel;
    }

    // ========== 加载评论 ==========
    private void loadComments() {
        commentModel.setRowCount(0);
        try {
            commentList = commentDAO.findByItem(String.valueOf(itemId), 100);
            for (Document doc : commentList) {
                String commentId = doc.getObjectId("_id").toString();
                boolean accepted = orderDAO.isCommentAccepted(commentId);
                commentModel.addRow(new Object[]{
                    doc.getString("user_id"),
                    doc.getInteger("rating") + " ⭐",
                    doc.getString("content"),
                    doc.getList("tags", String.class),
                    doc.getDate("created_at"),
                    accepted ? "已采纳" : "未采纳"
                });
            }
            if (commentList.isEmpty()) {
                commentModel.addRow(new Object[]{"暂无评论", "", "", "", "", ""});
            }
        } catch (Exception e) {
            commentModel.addRow(new Object[]{"加载评论失败: " + e.getMessage(), "", "", "", "", ""});
            e.printStackTrace();
        }
    }

    // 🆕 发表评论
    private void publishComment() {
        String content = commentContentArea.getText().trim();
        int rating = (int) ratingCombo.getSelectedItem();
        String tagsStr = tagsField.getText().trim();

        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入评论内容");
            return;
        }

        try {
            List<String> tagList = tagsStr.isEmpty() ? List.of() : List.of(tagsStr.split(","));
            commentDAO.insert(
                String.valueOf(currentUser.getUserId()),
                String.valueOf(itemId),
                content,
                rating,
                tagList
            );
            JOptionPane.showMessageDialog(this, "✅ 评论发表成功！");
            // 清空输入框
            commentContentArea.setText("");
            tagsField.setText("");
            // 刷新评论列表
            loadComments();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "发表评论失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 采纳评论（打赏） ==========
    private void adoptComment(int row) {
        try {
            if (commentList == null || row >= commentList.size()) {
                JOptionPane.showMessageDialog(this, "无效的评论");
                return;
            }

            Document comment = commentList.get(row);
            String commentId = comment.getObjectId("_id").toString();

            Map<String, Object> item = itemDAO.findById(itemId);
            BigDecimal reward = item.get("reward") != null ? (BigDecimal) item.get("reward") : BigDecimal.ZERO;
            if (reward.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "该问题没有悬赏金额，无法打赏");
                return;
            }

            if (orderDAO.isCommentAccepted(commentId)) {
                JOptionPane.showMessageDialog(this, "该评论已被采纳");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "确定要采纳该回答并打赏 ¥" + reward.toPlainString() + " 吗？",
                    "确认打赏", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            Long orderId = orderDAO.createRewardOrder(
                    currentUser.getUserId(),
                    itemId,
                    commentId,
                    reward
            );

            if (orderId != null) {
                JOptionPane.showMessageDialog(this, "打赏成功！订单ID: " + orderId);
                loadComments();
            } else {
                JOptionPane.showMessageDialog(this, "打赏失败");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "采纳失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}