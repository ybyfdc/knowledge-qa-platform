package com.knowledgeqa.dao.mysql;

import com.knowledgeqa.dao.BaseDAO;
import com.knowledgeqa.model.User;
import com.knowledgeqa.util.PasswordUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class UserDAO extends BaseDAO<User> {
    
    private static final String SQL_INSERT = 
        "INSERT INTO users (username, password_hash, role, status) VALUES (?, ?, ?, ?)";
    
    private static final String SQL_SELECT_BY_ID = 
        "SELECT * FROM users WHERE user_id = ?";
    
    private static final String SQL_SELECT_BY_USERNAME = 
        "SELECT * FROM users WHERE username = ?";
    
    private static final String SQL_UPDATE = 
        "UPDATE users SET status = ?, updated_at = ? WHERE user_id = ?";
    
    private static final String SQL_UPDATE_PASSWORD = 
        "UPDATE users SET password_hash = ?, updated_at = ? WHERE user_id = ?";
    
    private static final String SQL_DELETE = 
        "DELETE FROM users WHERE user_id = ?";
    
    private static final String SQL_SELECT_ALL = 
        "SELECT * FROM users ORDER BY created_at DESC LIMIT ?, ?";
    
    private static final String SQL_COUNT = 
        "SELECT COUNT(*) FROM users";
    
    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getInt("status"));
        user.setCreatedAt(rs.getTimestamp("created_at") != null ? 
            rs.getTimestamp("created_at").toLocalDateTime() : null);
        user.setUpdatedAt(rs.getTimestamp("updated_at") != null ? 
            rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return user;
    }
    
    public Long register(String username, String password) throws SQLException {
        String passwordHash = PasswordUtil.encryptPassword(password);
        return executeInsert(SQL_INSERT, username, passwordHash, "USER", 1);
    }
    
    public User findById(Long userId) throws SQLException {
        return queryOneOnMaster(SQL_SELECT_BY_ID, userId);
    }
    
    public User findByUsername(String username) throws SQLException {
        return queryOneOnMaster(SQL_SELECT_BY_USERNAME, username);
    }
    
    private User queryOneOnMaster(String sql, Object value) throws SQLException {
        try (Connection connection = getConnection(true);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, value);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRow(result) : null;
            }
        }
    }

    public boolean update(User user) throws SQLException {
        int rows = executeUpdate(SQL_UPDATE, 
            user.getStatus(),
            LocalDateTime.now(), user.getUserId());
        return rows > 0;
    }
    
    public boolean updatePassword(Long userId, String newPassword) throws SQLException {
        String passwordHash = PasswordUtil.encryptPassword(newPassword);
        int rows = executeUpdate(SQL_UPDATE_PASSWORD, passwordHash, LocalDateTime.now(), userId);
        return rows > 0;
    }
    
    public boolean delete(Long userId) throws SQLException {
        int rows = executeUpdate(SQL_DELETE, userId);
        return rows > 0;
    }
    
    public List<User> findAll(int page, int size) throws SQLException {
        int offset = (page - 1) * size;
        return queryList(SQL_SELECT_ALL, offset, size);
    }
    
    public long count() throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(SQL_COUNT);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } finally {
            closeResources(rs, ps, conn);
        }
    }
    
    public User login(String username, String password) throws SQLException {
        User user = findByUsername(username);
        if (user == null) {
            logger.warn("用户不存在: {}", username);
            return null;
        }
        if (user.getStatus() == 0) {
            logger.warn("用户已被禁用: {}", username);
            return null;
        }
        if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            logger.info("用户登录成功: {}", username);
            return user;
        } else {
            logger.warn("密码错误: {}", username);
            return null;
        }
    }
}