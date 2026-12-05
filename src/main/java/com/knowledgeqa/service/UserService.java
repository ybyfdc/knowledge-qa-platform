package com.knowledgeqa.service;

import com.knowledgeqa.dao.mysql.UserDAO;
import com.knowledgeqa.model.User;
import com.knowledgeqa.util.MongoDBUtil;
import com.knowledgeqa.util.PasswordUtil;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.Date;

public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private UserDAO userDAO = new UserDAO();

    public Long register(String username, String password) throws SQLException {
        if (userDAO.findByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }
        Long userId = userDAO.register(username, password);
        logger.info("用户注册成功: {}", username);
        return userId;
    }

    public User login(String username, String password) throws SQLException {
        User user = userDAO.login(username, password);
        if (user == null) {
            return null;
        }

        // 记录登录日志到 MongoDB
        try {
            Document log = new Document()
                .append("user_id", String.valueOf(user.getUserId()))
                .append("log_type", "LOGIN")
                .append("log_level", "INFO")
                .append("message", "用户登录成功: " + username)
                .append("action_detail", new Document("operation", "POST /api/login"))
                .append("timestamp", new Date());
            MongoDBUtil.getDatabase().getCollection("system_logs").insertOne(log);
        } catch (Exception e) {
            logger.warn("记录登录日志失败: {}", e.getMessage());
        }

        return user;
    }

    public User findByUsername(String username) throws SQLException {
        return userDAO.findByUsername(username);
    }

    public User findById(Long userId) throws SQLException {
        return userDAO.findById(userId);
    }

    public boolean updateUser(User user) throws SQLException {
        return userDAO.update(user);
    }

    public boolean changePassword(Long userId, String oldPassword, String newPassword) throws SQLException {
        User user = userDAO.findById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("原密码错误");
        }
        return userDAO.updatePassword(userId, newPassword);
    }

    public boolean isAdmin(Long userId) throws SQLException {
        User user = userDAO.findById(userId);
        return user != null && "ADMIN".equals(user.getRole());
    }
}