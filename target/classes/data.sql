-- data.sql (SQLite)
INSERT OR IGNORE INTO usuarios (id, nombre, email, linea_credito)
VALUES (1, 'Pedro Demo', 'pedro.demo@ejemplo.com', '1200.00');

INSERT OR IGNORE INTO productos (id, nombre, categoria, precio, max_cuotas, imagen_url)
VALUES
    (1, 'Audífonos Wireless Pro', 'Audio', '120.00', 3, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600'),
    (2, 'Smartwatch Serie X', 'Wearables', '210.00', 3, 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600'),
    (3, 'Cafetera Espresso Compacta', 'Hogar', '180.00', 4, 'https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?w=600');