-- Seed data for Muebles Lidex
-- Run after schema.sql has been executed

BEGIN;

-- ============================================================
-- CATEGORIAS
-- ============================================================
INSERT INTO categoria (nombre, descripcion) VALUES
    ('Madera', 'Maderas nobles, contrachapados y tableros'),
    ('Herrajes', 'Bisagras, correderas, tiradores y tornillería'),
    ('Pinturas y Barnices', 'Acabados, lacas, barnices y tintes'),
    ('Telas y Tapicería', 'Telas, espumas y rellenos para tapizado'),
   ('Cristales y Espejos', 'Lunas, espejos y cristales templados');

-- ============================================================
-- MATERIALES
-- ============================================================
INSERT INTO material (nombre, descripcion, unidad_medida, stock_minimo, id_categoria) VALUES
    ('Roble Macizo', 'Tablas de roble europeo 2.5m x 30cm', 'm²', 50, 1),
    ('Contrachapado 18mm', 'Tablero contrachapado de abedul 2440x1220mm', 'unidades', 20, 1),
    ('MDF 15mm', 'Tablero MDF lijado 2440x1220mm', 'unidades', 30, 1),
    ('Bisagra Invisible', 'Bisagra oculta con amortiguación', 'unidades', 100, 2),
    ('Corredera Metálica', 'Corredera para cajón 45cm', 'pares', 40, 2),
    ('Tirador Acero', 'Tirador de acero cepillado 128mm', 'unidades', 80, 2),
    ('Tornillo Autorroscante 4x40', 'Tornillo autorroscante para madera', 'caja (100 uds)', 10, 2),
    ('Barniz Mate', 'Barniz poliuretánico al agua mate 5L', 'litros', 15, 3),
    ('Laca Blanca', 'Laca blanca brillante 5L', 'litros', 10, 3),
    ('Tinte Nogal', 'Tinte para madera color nogal 1L', 'litros', 8, 3),
    ('Tela Microfibra', 'Tela microfibra antimanchas 140cm ancho', 'metros', 30, 4),
    ('Espuma D-35', 'Espuma de poliuretano densidad 35 200x100x10cm', 'planchas', 10, 4),
    ('Grapa Tapicero', 'Grapas para tapicero 10mm', 'caja (5000 uds)', 5, 4),
    ('Cristal Templado 4mm', 'Cristal templado transparente 4mm', 'm²', 10, 5),
    ('Espejo Biselado', 'Espejo biselado 4mm 60x80cm', 'unidades', 5, 5);

-- ============================================================
-- PROVEEDORES
-- ============================================================
INSERT INTO proveedor (nombre, telefono, correo) VALUES
    ('Maderas del Norte S.A.', '+34 941 123 456', 'pedidos@maderasnorte.es'),
    ('Ferretería Industrial López', '+34 934 789 012', 'ventas@ferreterialopez.es'),
    ('Pinturas y Barnices SL', '+34 915 555 789', 'info@pinturassl.es'),
    ('Textiles Hogar S.A.', '+34 936 321 654', 'comercial@textileshogar.es'),
    ('Cristalería Moderna', '+34 944 111 222', 'pedidos@cristaleriamoderna.es');

-- ============================================================
-- SUMINISTRA (proveedor -> material con precio)
-- ============================================================
INSERT INTO suministra (id_proveedor, id_material, precio_suministro) VALUES
    (1, 1, 45.50), (1, 2, 32.00), (1, 3, 28.75),
    (2, 4, 3.20), (2, 5, 8.50), (2, 6, 4.10), (2, 7, 2.80),
    (3, 8, 22.00), (3, 9, 25.50), (3, 10, 12.40),
    (4, 11, 15.80), (4, 12, 35.00), (4, 13, 6.50),
    (5, 14, 55.00), (5, 15, 42.00);

-- ============================================================
-- CLIENTES
-- ============================================================
INSERT INTO cliente (nombre, telefono) VALUES
    ('Hogar y Deco SL', '913 654 321'),
    ('Restaurante El Buen Sabor', '934 567 890'),
    ('Hotel Central Palace', '915 111 222'),
    ('Inmobiliaria Urbana', '944 333 444'),
    ('Particular - Marta García', '612 345 678');

-- ============================================================
-- PROYECTOS
-- ============================================================
INSERT INTO proyecto (codigo_nombre, fecha_inicio, fecha_fin_prevista, id_cliente) VALUES
    ('Mobiliario Oficina HYD-2024', '2024-01-15', '2024-03-30', 1),
    ('Reforma Cocina RBS-2024', '2024-02-01', '2024-04-15', 2),
    ('Amueblamiento Habitaciones HCP-2024', '2024-03-01', '2024-06-30', 3),
    ('Exposición Venta IU-2024', '2024-04-01', '2024-05-15', 4),
    ('Cocina Integrada MG-2024', '2024-04-15', '2024-05-30', 5);

-- ============================================================
-- FACTURAS DE COMPRA
-- ============================================================
INSERT INTO factura_compra (numero, fecha_emision, monto_total) VALUES
    ('FC-2024-001', '2024-01-10', 1250.00),
    ('FC-2024-002', '2024-02-05', 876.50);

-- ============================================================
-- ENTRADAS (recepcion de materiales)
-- ============================================================
INSERT INTO entrada (fecha_recepcion, cantidad_recibida, costo_unitario, fecha_caducidad, id_factura_compra, id_proveedor, id_material) VALUES
    ('2024-01-12', 50.00, 45.50, NULL, 1, 1, 1),
    ('2024-01-12', 30.00, 32.00, NULL, 1, 1, 2),
    ('2024-01-12', 40.00, 28.75, NULL, 1, 1, 3),
    ('2024-02-07', 200.00, 3.20, NULL, 2, 2, 4),
    ('2024-02-07', 60.00, 8.50, NULL, 2, 2, 5),
    ('2024-02-07', 150.00, 4.10, NULL, 2, 2, 6);

-- ============================================================
-- SALIDAS (consumo de materiales en proyectos)
-- ============================================================
INSERT INTO salida (fecha, cantidad, id_entrada, id_proyecto) VALUES
    ('2024-01-20', 20.00, 1, 1),
    ('2024-01-20', 10.00, 2, 1),
    ('2024-02-15', 15.00, 1, 2),
    ('2024-02-15', 8.00, 3, 2);

-- ============================================================
-- PRODUCTOS (bienes terminados)
-- ============================================================
INSERT INTO producto (nombre, cantidad_producida, fecha_produccion, precio_venta_unitario, id_proyecto) VALUES
    ('Escritorio Ejecutivo Roble', 10, '2024-02-28', 350.00, 1),
    ('Silla Oficina Tapizada', 20, '2024-03-01', 180.00, 1),
    ('Mesa Cocina 150cm', 5, '2024-03-15', 250.00, 2),
    ('Armario Empotrado 2puertas', 8, '2024-04-20', 420.00, 3);

-- ============================================================
-- LOTES DE SALIDA -> FACTURAS DE VENTA
-- ============================================================
INSERT INTO lote_salida (fecha_envio, destino) VALUES
    ('2024-03-05', 'Calle Mayor 15, Madrid'),
    ('2024-04-01', 'Avda. Diagonal 234, Barcelona');

-- Asignar productos a los lotes
UPDATE producto SET id_lote_salida = 1 WHERE id_producto IN (1, 2);
UPDATE producto SET id_lote_salida = 2 WHERE id_producto = 3;

INSERT INTO factura_venta (numero, fecha, monto_total, id_cliente, id_lote_salida) VALUES
    ('FV-2024-001', '2024-03-05', 7100.00, 1, 1),
    ('FV-2024-002', '2024-04-01', 1250.00, 2, 2);

COMMIT;
