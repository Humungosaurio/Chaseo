-- schema.sql (SQLite)
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    linea_credito TEXT NOT NULL DEFAULT '500.00'
);

CREATE TABLE IF NOT EXISTS productos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    categoria TEXT NOT NULL,
    precio TEXT NOT NULL,
    max_cuotas INTEGER NOT NULL DEFAULT 3,
    imagen_url TEXT
);

CREATE TABLE IF NOT EXISTS ordenes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id),
    producto_id INTEGER NOT NULL REFERENCES productos(id),
    monto_total TEXT NOT NULL,
    monto_inicial TEXT NOT NULL,
    cantidad_cuotas INTEGER NOT NULL,
    estado TEXT NOT NULL DEFAULT 'ACTIVA',
    creada_en TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS cuotas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    orden_id INTEGER NOT NULL REFERENCES ordenes(id) ON DELETE CASCADE,
    numero_cuota INTEGER NOT NULL,
    monto TEXT NOT NULL,
    fecha_vencimiento TEXT NOT NULL,
    fecha_pago TEXT,
    estado TEXT NOT NULL DEFAULT 'PENDIENTE'
);