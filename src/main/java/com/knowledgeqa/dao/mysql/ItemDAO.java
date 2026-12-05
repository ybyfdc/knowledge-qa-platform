package com.knowledgeqa.dao.mysql;

import com.knowledgeqa.dao.BaseDAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ItemDAO extends BaseDAO<Map<String, Object>> {

    @Override
    protected Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> item = new HashMap<>();
        item.put("item_id", rs.getLong("item_id"));
        item.put("title", rs.getString("title"));
        item.put("category_id", rs.getObject("category_id"));
        item.put("user_id", rs.getLong("user_id"));
        item.put("status", rs.getInt("status"));
        item.put("views", rs.getInt("views"));
        item.put("reward", rs.getBigDecimal("reward"));
        item.put("created_at", rs.getTimestamp("created_at"));
        item.put("updated_at", rs.getTimestamp("updated_at"));
        return item;
    }

    // ========== 基础CRUD ==========

    public Long insert(String title, Long categoryId, Long userId, Integer status, BigDecimal reward) throws SQLException {
        return executeInsert(
            "INSERT INTO items (title, category_id, user_id, status, reward) VALUES (?, ?, ?, ?, ?)",
            title, categoryId, userId, status, reward
        );
    }

    public List<Map<String, Object>> findAll() throws SQLException {
        return queryList("SELECT * FROM items ORDER BY created_at DESC");
    }

    public List<Map<String, Object>> findByPage(int page, int size) throws SQLException {
        int offset = (page - 1) * size;
        return queryList("SELECT * FROM items ORDER BY created_at DESC LIMIT ?, ?", offset, size);
    }

    public Map<String, Object> findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM items WHERE item_id = ?", id);
    }

    public List<Map<String, Object>> findByUser(Long userId) throws SQLException {
        return queryList("SELECT * FROM items WHERE user_id = ? ORDER BY created_at DESC", userId);
    }

    public List<Map<String, Object>> findByCategory(Long categoryId) throws SQLException {
        return queryList("SELECT * FROM items WHERE category_id = ? ORDER BY created_at DESC", categoryId);
    }

    public List<Map<String, Object>> findByStatus(Integer status) throws SQLException {
        return queryList("SELECT * FROM items WHERE status = ? ORDER BY created_at DESC", status);
    }

    // ========== 更新方法 ==========

    public boolean updateStatus(Long id, Integer status) throws SQLException {
        return executeUpdate("UPDATE items SET status = ? WHERE item_id = ?", status, id) > 0;
    }

    public boolean incrementViews(Long id) throws SQLException {
        return executeUpdate("UPDATE items SET views = views + 1 WHERE item_id = ?", id) > 0;
    }

    public boolean updateItem(Long itemId, String title, Long categoryId, Integer status) throws SQLException {
        return executeUpdate(
            "UPDATE items SET title = ?, category_id = ?, status = ? WHERE item_id = ?",
            title, categoryId, status, itemId
        ) > 0;
    }

    // ========== 删除方法 ==========

    public boolean delete(Long id) throws SQLException {
        return executeUpdate("DELETE FROM items WHERE item_id = ?", id) > 0;
    }

    public boolean hasOrders(Long itemId) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE item_id = ?");
            ps.setLong(1, itemId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    public boolean deleteWithCheck(Long itemId) throws SQLException {
        if (hasOrders(itemId)) {
            throw new SQLException("该问答存在付费订单，无法删除");
        }
        return delete(itemId);
    }

    // ========== 其他 ==========

    public long count() throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement("SELECT COUNT(*) FROM items");
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } finally {
            closeResources(rs, ps, conn);
        }
    }
}