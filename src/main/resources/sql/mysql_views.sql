-- ============================================
-- 视图创建脚本
-- ============================================

USE knowledge_qa;

-- 视图1：用户详细信息视图
CREATE OR REPLACE VIEW v_user_detail AS
SELECT 
    u.user_id,
    u.username,
    u.role,
    u.status AS user_status,
    u.created_at
FROM users u;

-- 视图2：问题汇总视图
CREATE OR REPLACE VIEW v_item_summary AS
SELECT 
    i.item_id,
    i.title,
    i.status,
    i.views,
    i.created_at,
    u.username AS author_name,
    c.name AS category_name
FROM items i
JOIN users u ON i.user_id = u.user_id
LEFT JOIN categories c ON i.category_id = c.category_id;