CREATE TABLE `drop_event` (
    id              BIGINT         NOT NULL AUTO_INCREMENT COMMENT 'Event ID',
    name            VARCHAR(100)   NOT NULL COMMENT 'Event name',
    commodity_id    BIGINT         NOT NULL COMMENT 'Referenced commodity ID',
    original_price  DECIMAL(10, 2) NOT NULL COMMENT 'Original price',
    drop_price      DECIMAL(10, 2) NOT NULL COMMENT 'Flash sale price',
    status          INT            NOT NULL DEFAULT 0 COMMENT 'Event status - 0: Inactive, 1: Active',
    start_time      DATETIME       NOT NULL COMMENT 'Event start time',
    end_time        DATETIME       NOT NULL COMMENT 'Event end time',
    total_stock     INT            UNSIGNED NOT NULL COMMENT 'Total allocated stock',
    available_stock INT            UNSIGNED NOT NULL COMMENT 'Remaining available stock',
    locked_stock    INT            UNSIGNED NOT NULL COMMENT 'Reserved stock',
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX           idx_commodity_id (commodity_id),
    INDEX           idx_status_time (status, start_time, end_time),
    CONSTRAINT chk_event_status CHECK (status IN (0, 1)),
    CONSTRAINT chk_activity_time CHECK (end_time > start_time),
    CONSTRAINT chk_stock_consistency CHECK (available_stock + locked_stock <= total_stock)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Drop event table';


CREATE TABLE `drop_commodity` (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Commodity ID',
    name VARCHAR(100) NOT NULL COMMENT 'Commodity name',
    description TEXT NOT NULL COMMENT 'Commodity description',
    price DECIMAL(10, 2) NOT NULL COMMENT 'Regular price',
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Drop commodity table';