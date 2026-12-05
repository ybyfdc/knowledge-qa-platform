-- ============================================
-- 触发器脚本
-- ============================================

USE knowledge_qa;

-- 触发器1：新问题创建时自动记录日志
DROP TRIGGER IF EXISTS trg_item_created;
DELIMITER //
CREATE TRIGGER trg_item_created
AFTER INSERT ON items
FOR EACH ROW
BEGIN
    -- 这里可以插入到日志表，但因为没有system_logs表，
    -- 后续会通过Java代码记录到MongoDB
    -- 这里留空，由Java处理
END //
DELIMITER ;

-- 触发器2：订单状态变更时记录日志
DROP TRIGGER IF EXISTS trg_order_status_update;
DELIMITER //
CREATE TRIGGER trg_order_status_update
AFTER UPDATE ON orders
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        -- 留空，由Java处理日志记录到MongoDB
        SET @log_msg = CONCAT('订单', NEW.order_id, '状态从', OLD.status, '变更为', NEW.status);
    END IF;
END //
DELIMITER ;