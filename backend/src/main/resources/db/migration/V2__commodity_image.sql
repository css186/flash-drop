CREATE TABLE `drop_commodity_image` (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'Image ID',
    commodity_id  BIGINT        NULL     COMMENT 'Referenced commodity ID (nullable when detached)',
    image_url     VARCHAR(500)  NOT NULL COMMENT 'Image URL or path',
    is_cover      TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '1: Cover image, 0: Gallery image',
    sort_order    INT           NOT NULL DEFAULT 0 COMMENT 'Display order ascending',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_commodity_sort (commodity_id, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Commodity gallery images';