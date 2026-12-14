INSERT IGNORE INTO drop_commodity (id, name, description, price)
VALUES
    (1, 'iPhone 16 Pro 256GB', 'Flagship smartphone limited drop', 999.00),
    (2, 'AirPods Pro 2', 'Active noise cancellation wireless earbuds', 249.00);

INSERT IGNORE INTO drop_event (
    id, name, commodity_id, original_price, drop_price, status,
    start_time, end_time, total_stock, available_stock, locked_stock
) VALUES
    (1, 'iPhone 16 Pro Flash Drop', 1, 999.00, 599.00, 1,
     NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 100, 100, 0),
    (2, 'AirPods Pro Flash Drop', 2, 249.00, 149.00, 1,
     NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 50, 50, 0);