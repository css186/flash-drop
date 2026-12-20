CREATE TABLE `drop_order` (
    id                  BIGINT          NOT NULL AUTO_INCREMENT COMMENT 'Order ID',
    order_no            VARCHAR(100)    NOT NULL COMMENT 'Order number',
    order_status        INT             NOT NULL DEFAULT 0 COMMENT 'Order status',
    drop_event_id       BIGINT          NOT NULL,
    user_id             BIGINT          NOT NULL,
    order_amount        DECIMAL(10, 2)  UNSIGNED NOT NULL,
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expire_at           DATETIME        NOT NULL,
    paid_at             DATETIME        NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    INDEX idx_user_created (user_id, created_at),
    INDEX idx_user_event (user_id, drop_event_id),
    INDEX idx_event_id (drop_event_id),
    INDEX idx_status_expire (order_status, expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Order table';


CREATE TABLE `drop_user` (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT 'User ID',
    username        VARCHAR(50)     NOT NULL COMMENT 'Username',
    email           VARCHAR(100)    NULL DEFAULT NULL COMMENT 'Email address',
    phone           VARCHAR(20)     NULL DEFAULT NULL COMMENT 'Phone number',
    password        VARCHAR(255)    NOT NULL COMMENT 'Password hashed',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='User table';
