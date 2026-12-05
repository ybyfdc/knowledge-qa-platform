package com.knowledgeqa.dao.mysql;

import com.knowledgeqa.dao.BaseDAO;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO extends BaseDAO<Map<String, Object>> {

    @Override
    protected Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> order = new HashMap<>();
        order.put("order_id", rs.getLong("order_id"));
        order.put("user_id", rs.getLong("user_id"));
        order.put("item_id", rs.getLong("item_id"));
        order.put("amount", rs.getBigDecimal("amount"));
        order.put("status", rs.getInt("status"));
        order.put("comment_id", rs.getObject("comment_id"));
        order.put("order_type", rs.getString("order_type"));
        order.put("created_at", rs.getTimestamp("created_at"));
        order.put("updated_at", rs.getTimestamp("updated_at"));
        return order;
    }

    // ========== 基础CRUD ==========

    public Long insert(Long userId, Long itemId, BigDecimal amount, Integer status) throws SQLException {
        return executeInsert(
            "INSERT INTO orders (user_id, item_id, amount, status) VALUES (?, ?, ?, ?)",
            userId, itemId, amount, status
        );
    }

    public List<Map<String, Object>> findAll() throws SQLException {
        return queryList("SELECT * FROM orders ORDER BY created_at DESC");
    }

    public Map<String, Object> findById(Long orderId) throws SQLException {
        return queryOne("SELECT * FROM orders WHERE order_id = ?", orderId);
    }

    public List<Map<String, Object>> findByUser(Long userId) throws SQLException {
        return queryList("SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC", userId);
    }

    public List<Map<String, Object>> findByStatus(Integer status) throws SQLException {
        return queryList("SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC", status);
    }

    // ========== 事务方法：创建订单（付费提问） ==========

    public Long createOrder(Long userId, Long itemId, BigDecimal amount) throws SQLException {
        Connection conn = null;
        PreparedStatement ps1 = null;
        PreparedStatement ps2 = null;
        ResultSet rs = null;
        Long orderId = null;

        try {
            conn = getTransactionConnection();
            conn.setAutoCommit(false);

            // 插入订单
            String sql1 = "INSERT INTO orders (user_id, item_id, amount, status, order_type) VALUES (?, ?, ?, 0, 'QUESTION')";
            ps1 = conn.prepareStatement(sql1, PreparedStatement.RETURN_GENERATED_KEYS);
            ps1.setLong(1, userId);
            ps1.setLong(2, itemId);
            ps1.setBigDecimal(3, amount);
            ps1.executeUpdate();

            rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getLong(1);
            }

            // 更新问题状态
            String sql2 = "UPDATE items SET status = 2 WHERE item_id = ?";
            ps2 = conn.prepareStatement(sql2);
            ps2.setLong(1, itemId);
            ps2.executeUpdate();

            conn.commit();
            logger.info("订单创建成功，orderId: {}", orderId);
            return orderId;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.error("订单创建失败，事务回滚", e);
                } catch (SQLException ex) {
                    logger.error("回滚失败", ex);
                }
            }
            throw new SQLException("订单创建失败: " + e.getMessage(), e);
        } finally {
            closeResources(rs, ps1, conn);
            if (ps2 != null) ps2.close();
        }
    }

    // ========== 新增：打赏订单 ==========

    public boolean isCommentAccepted(String commentId) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE comment_id = ? AND status = 1");
            ps.setString(1, commentId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    public Long createRewardOrder(Long userId, Long itemId, String commentId, BigDecimal amount) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Long orderId = null;

        try {
            conn = getTransactionConnection();
            conn.setAutoCommit(false);

            String sql = "INSERT INTO orders (user_id, item_id, comment_id, amount, status, order_type) VALUES (?, ?, ?, ?, 1, 'REWARD')";
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setLong(1, userId);
            ps.setLong(2, itemId);
            ps.setString(3, commentId);
            ps.setBigDecimal(4, amount);
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getLong(1);
            }

            conn.commit();
            logger.info("打赏订单创建成功，orderId: {}", orderId);
            return orderId;

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { logger.error("回滚失败", ex); }
            }
            throw new SQLException("打赏订单创建失败: " + e.getMessage(), e);
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    // ========== 更新方法 ==========

    public boolean updateStatus(Long orderId, Integer status) throws SQLException {
        return executeUpdate("UPDATE orders SET status = ? WHERE order_id = ?", status, orderId) > 0;
    }

    // ========== 统计方法 ==========

    public BigDecimal getTotalAmountByUser(Long userId) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection(false);
            ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(amount), 0) FROM orders WHERE user_id = ? AND status = 1"
            );
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
            return BigDecimal.ZERO;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    // ========== 存储过程 ==========

    public List<Map<String, Object>> getMonthlyReport(String reportDate) throws SQLException {
        Connection conn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            conn = getConnection(false);
            cs = conn.prepareCall("{CALL sp_monthly_report(?)}");
            cs.setString(1, reportDate);
            rs = cs.executeQuery();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("month", rs.getString("month"));
                row.put("active_users", rs.getInt("active_users"));
                row.put("total_orders", rs.getInt("total_orders"));
                row.put("total_amount", rs.getBigDecimal("total_amount"));
                results.add(row);
            }
            return results;

        } catch (Exception e) {
            logger.error("月度报表查询失败", e);
            throw new SQLException("月度报表查询失败: " + e.getMessage(), e);
        } finally {
            closeResources(rs, (PreparedStatement) cs, conn);
        }
    }
}