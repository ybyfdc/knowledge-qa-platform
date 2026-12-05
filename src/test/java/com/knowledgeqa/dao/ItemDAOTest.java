package com.knowledgeqa.dao;

import com.knowledgeqa.dao.mysql.ItemDAO;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;   // ✅ 新增导入
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ItemDAOTest {

    private static ItemDAO itemDAO = new ItemDAO();
    private static Long testItemId;

    @Test
    @Order(1)
    void testInsert() throws Exception {
        testItemId = itemDAO.insert("测试问题", 1L, 5L, 1, BigDecimal.ZERO);  // ✅ 增加悬赏参数
        assertNotNull(testItemId);
        System.out.println("✅ 插入问题成功，ID: " + testItemId);
    }

    @Test
    @Order(2)
    void testFindAll() throws Exception {
        List<Map<String, Object>> items = itemDAO.findAll();
        assertNotNull(items);
        assertTrue(items.size() > 0);
        System.out.println("✅ 查询问题列表成功，共 " + items.size() + " 条");
    }

    @Test
    @Order(3)
    void testFindById() throws Exception {
        Map<String, Object> item = itemDAO.findById(testItemId);
        assertNotNull(item);
        assertEquals("测试问题", item.get("title"));
        System.out.println("✅ 根据ID查询问题成功");
    }

    @Test
    @Order(4)
    void testIncrementViews() throws Exception {
        boolean result = itemDAO.incrementViews(testItemId);
        assertTrue(result);
        Map<String, Object> item = itemDAO.findById(testItemId);
        assertEquals(1, item.get("views"));
        System.out.println("✅ 浏览量+1成功");
    }

    @Test
    @Order(5)
    void testDelete() throws Exception {
        boolean result = itemDAO.delete(testItemId);
        assertTrue(result);
        Map<String, Object> item = itemDAO.findById(testItemId);
        assertNull(item);
        System.out.println("✅ 删除问题成功");
    }
}