package com.knowledgeqa.dao.mysql;

import com.knowledgeqa.dao.BaseDAO;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryDAO extends BaseDAO<Map<String, Object>> {

    @Override
    protected Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> category = new HashMap<>();
        category.put("category_id", rs.getLong("category_id"));
        category.put("name", rs.getString("name"));
        category.put("parent_id", rs.getObject("parent_id"));
        category.put("created_at", rs.getTimestamp("created_at"));
        return category;
    }

    // ---------- CRUD ----------
    public Long insert(String name, Long parentId) throws SQLException {
        return executeInsert(
            "INSERT INTO categories (name, parent_id) VALUES (?, ?)",
            name, parentId
        );
    }

    public List<Map<String, Object>> findAll() throws SQLException {
        return queryList("SELECT * FROM categories ORDER BY parent_id, name");
    }

    public Map<String, Object> findById(Long id) throws SQLException {
        return queryOne("SELECT * FROM categories WHERE category_id = ?", id);
    }

    public List<Map<String, Object>> findByParent(Long parentId) throws SQLException {
        return queryList("SELECT * FROM categories WHERE parent_id = ?", parentId);
    }

    public boolean update(Long id, String name) throws SQLException {
        return executeUpdate(
            "UPDATE categories SET name = ? WHERE category_id = ?",
            name, id
        ) > 0;
    }

    public boolean delete(Long id) throws SQLException {
        // 检查是否有子分类或问答（建议在业务层检查，但这里只做删除）
        return executeUpdate(
            "DELETE FROM categories WHERE category_id = ?",
            id
        ) > 0;
    }

    // ---------- 树形结构 ----------
    public List<Map<String, Object>> getTree() throws SQLException {
        List<Map<String, Object>> all = findAll();
        List<Map<String, Object>> tree = new ArrayList<>();
        for (Map<String, Object> cat : all) {
            if (cat.get("parent_id") == null) {
                tree.add(cat);
                cat.put("children", getChildren(all, (Long) cat.get("category_id")));
            }
        }
        return tree;
    }

    private List<Map<String, Object>> getChildren(List<Map<String, Object>> all, Long parentId) {
        List<Map<String, Object>> children = new ArrayList<>();
        for (Map<String, Object> cat : all) {
            Long pid = (Long) cat.get("parent_id");
            if (pid != null && pid.equals(parentId)) {
                children.add(cat);
                cat.put("children", getChildren(all, (Long) cat.get("category_id")));
            }
        }
        return children;
    }
}