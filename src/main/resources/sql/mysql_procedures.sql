-- ============================================
-- 存储过程脚本
-- ============================================

USE knowledge_qa;

-- 存储过程1：月度报表
DELIMITER //
CREATE PROCEDURE sp_monthly_report(IN report_date DATE)
BEGIN
    SELECT 
        DATE_FORMAT(created_at, '%Y-%m') AS month,
        COUNT(DISTINCT user_id) AS active_users,
        COUNT(*) AS total_orders,
        SUM(amount) AS total_amount
    FROM orders
    WHERE DATE_FORMAT(created_at, '%Y-%m') = DATE_FORMAT(report_date, '%Y-%m')
    GROUP BY DATE_FORMAT(created_at, '%Y-%m');
END //
DELIMITER ;

-- 存储过程2：更新问题统计
DELIMITER //
CREATE PROCEDURE sp_update_item_stats(IN item_id_param BIGINT)
BEGIN
    DECLARE view_count INT DEFAULT 0;
    DECLARE comment_count INT DEFAULT 0;
    
    -- 从MongoDB同步统计数据（这里先用默认值）
    UPDATE items 
    SET views = views + 1
    WHERE item_id = item_id_param;
END //
DELIMITER ;