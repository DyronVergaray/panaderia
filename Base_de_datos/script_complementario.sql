
-- ── 2. Convertir PKs a IDENTITY (si no lo son aún) ───────────────────────
--    Si tu BD ya tiene IDENTITY en las PKs, omite los bloques
--    de recreación y usa directamente los INSERT de medición.

-- Ejemplo para Usuario_Perfil (ajusta el resto igual si es necesario):
-- Si id_cliente NO es IDENTITY, recrea la tabla con IDENTITY.
-- Para simplificar, aquí asumimos que IDENTITY ya está configurado
-- o que el DBA lo gestiona. El DAO usa RETURN_GENERATED_KEYS.

-- ── 3. Insertar las 4 mediciones base (ejecutar una sola vez) ────────────
IF NOT EXISTS (SELECT 1 FROM Medicion WHERE id_medicion = 1)
    INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (1, 'Kilogramos');

IF NOT EXISTS (SELECT 1 FROM Medicion WHERE id_medicion = 2)
    INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (2, 'Gramos');

IF NOT EXISTS (SELECT 1 FROM Medicion WHERE id_medicion = 3)
    INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (3, 'Litros');

IF NOT EXISTS (SELECT 1 FROM Medicion WHERE id_medicion = 4)
    INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (4, 'Mililitros');

-- ── 4. Admin por defecto (contraseña: admin123) ───────────────────────────
--    Hash MD5 de "admin123" = 0192023a7bbd73250516f069df18b500
IF NOT EXISTS (SELECT 1 FROM Usuario_Perfil WHERE email = 'admin@panaderia.com')
    INSERT INTO Usuario_Perfil
        (tipo_usuario, primer_nombre, primer_apellido, segundo_apellido,
         email, direccion, telefono, password)
    VALUES
        ('admin', 'Super', 'Admin', '',
         'admin@panaderia.com', 'Panadería Central', '000000000',
         '0192023a7bbd73250516f069df18b500');

-- ── 5. Producto de ejemplo ────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM Producto WHERE nombre_producto = 'Pan francés (50 und)')
    INSERT INTO Producto (nombre_producto, descripcion, precio_unitario)
    VALUES ('Pan francés (50 und)', 'Paquete de 50 panes franceses artesanales', 15.00);

IF NOT EXISTS (SELECT 1 FROM Producto WHERE nombre_producto = 'Torta de chocolate')
    INSERT INTO Producto (nombre_producto, descripcion, precio_unitario)
    VALUES ('Torta de chocolate', 'Torta de 1 kg con relleno de chocolate', 45.00);

IF NOT EXISTS (SELECT 1 FROM Producto WHERE nombre_producto = 'Ciabatta (12 und)')
    INSERT INTO Producto (nombre_producto, descripcion, precio_unitario)
    VALUES ('Ciabatta (12 und)', 'Docena de ciabattas italianas', 22.50);
