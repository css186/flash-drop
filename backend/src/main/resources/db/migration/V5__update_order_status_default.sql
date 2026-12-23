ALTER TABLE drop_order
MODIFY COLUMN order_status INT NOT NULL DEFAULT 1 COMMENT 'Order status - 0: failed, 1: pending, 2: paid';