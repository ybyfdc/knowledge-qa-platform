package com.knowledgeqa.dao;

import com.knowledgeqa.util.MySQLDBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseDAO<T> {
    protected static final Logger logger = LoggerFactory.getLogger(BaseDAO.class);
    
    /**
     * 获取连接（默认从库，读操作）
     */
    protected Connection getConnection() throws SQLException {
        return MySQLDBUtil.getSlaveConnection();
    }
    
    /**
     * 获取连接（指定读写类型）
     * @param isWrite true=主库(写)，false=从库(读)
     */
    protected Connection getConnection(boolean isWrite) throws SQLException {
        return MySQLDBUtil.getConnection(isWrite);
    }
    
    /**
     * 获取事务连接（必须主库）
     */
    protected Connection getTransactionConnection() throws SQLException {
        return MySQLDBUtil.getMasterConnection();
    }
    
    // ========== 读操作：使用从库 ==========
    
    protected T queryOne(String sql, Object... params) throws SQLException {
        List<T> list = queryList(sql, params);
        return list.isEmpty() ? null : list.get(0);
    }
    
    protected List<T> queryList(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<T> list = new ArrayList<>();
        try {
            conn = getConnection(false);
            ps = conn.prepareStatement(sql);
            setParameters(ps, params);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } finally {
            closeResources(rs, ps, conn);
        }
    }
    
    // ========== 写操作：使用主库 ==========
    
    protected int executeUpdate(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection(true);
            ps = conn.prepareStatement(sql);
            setParameters(ps, params);
            return ps.executeUpdate();
        } finally {
            closeResources(ps, conn);
        }
    }
    
    protected Long executeInsert(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection(true);
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            setParameters(ps, params);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return null;
        } finally {
            closeResources(rs, ps, conn);
        }
    }
    
    // ========== 公共方法 ==========
    
    protected abstract T mapRow(ResultSet rs) throws SQLException;
    
    protected void closeResources(ResultSet rs, PreparedStatement ps, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { logger.error("关闭ResultSet失败", e); }
        try { if (ps != null) ps.close(); } catch (SQLException e) { logger.error("关闭PreparedStatement失败", e); }
        try { if (conn != null) conn.close(); } catch (SQLException e) { logger.error("关闭Connection失败", e); }
    }
    
    protected void closeResources(PreparedStatement ps, Connection conn) {
        closeResources(null, ps, conn);
    }
    
    protected void setParameters(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}