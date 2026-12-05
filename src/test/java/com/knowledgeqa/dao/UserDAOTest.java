package com.knowledgeqa.dao;

import com.knowledgeqa.dao.mysql.UserDAO;
import com.knowledgeqa.model.User;
import com.knowledgeqa.service.UserService;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserDAOTest {

    private static UserDAO userDAO = new UserDAO();

    @Test
    @Order(1)
    void testRegister() throws SQLException {
        Long userId = userDAO.register("junit_test", "qa-test-password");
        assertNotNull(userId, "注册应该返回用户ID");
        System.out.println("✅ 注册成功，用户ID: " + userId);
    }

    @Test
    @Order(2)
    void testFindByUsername() throws SQLException {
        User user = userDAO.findByUsername("junit_test");
        assertNotNull(user, "应该找到用户");
        assertEquals("junit_test", user.getUsername());
        System.out.println("✅ 查询用户名成功: " + user.getUsername());
    }

    @Test
    @Order(3)
    void testLogin() throws SQLException {
        UserService service = new UserService();
        String initialHash = userDAO.findByUsername("junit_test").getPasswordHash();
        assertNull(service.login("junit_test", "incorrect-test-input"));
        assertEquals(initialHash, userDAO.findByUsername("junit_test").getPasswordHash());

        User user = userDAO.login("junit_test", "qa-test-password");
        assertNotNull(user, "登录应该成功");
        assertEquals("junit_test", user.getUsername());
        System.out.println("✅ 登录成功: " + user.getUsername());
    }

    @Test
    @Order(4)
    void testUpdate() throws SQLException {
        User user = userDAO.findByUsername("junit_test");
        assertNotNull(user);
        user.setStatus(0);
        boolean result = userDAO.update(user);
        assertTrue(result, "更新应该成功");

        User updated = userDAO.findById(user.getUserId());
        assertEquals(0, updated.getStatus());
        assertNull(new UserService().login("junit_test", "qa-test-password"));
        System.out.println("✅ 更新用户信息成功");
    }

    @Test
    @Order(5)
    void testFindAll() throws SQLException {
        List<User> users = userDAO.findAll(1, 10);
        assertNotNull(users);
        assertTrue(users.size() > 0);
        System.out.println("✅ 查询用户列表成功，共 " + users.size() + " 条");
    }

    @Test
    @Order(6)
    void testDelete() throws SQLException {
        User user = userDAO.findByUsername("junit_test");
        assertNotNull(user);
        boolean result = userDAO.delete(user.getUserId());
        assertTrue(result, "删除应该成功");

        User deleted = userDAO.findByUsername("junit_test");
        assertNull(deleted, "删除后用户应该不存在");
        System.out.println("✅ 删除用户成功");
    }
}