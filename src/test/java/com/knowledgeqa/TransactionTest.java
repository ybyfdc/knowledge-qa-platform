package com.knowledgeqa;

import com.knowledgeqa.dao.mysql.OrderDAO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionTest {

    private OrderDAO orderDAO = new OrderDAO();

    @Test
    void testCreateOrderSuccess() throws SQLException {
        Long orderId = orderDAO.createOrder(5L, 9L, new BigDecimal("9.99"));
        assertNotNull(orderId);
        System.out.println("✅ 事务测试通过，订单创建成功，ID: " + orderId);
    }

    @Test
    void testCreateOrderWithInvalidItem() {
        Exception exception = assertThrows(SQLException.class, () -> {
            orderDAO.createOrder(5L, 99999L, new BigDecimal("9.99"));
        });
        assertNotNull(exception);
        System.out.println("✅ 事务回滚测试通过: " + exception.getMessage());
    }
}