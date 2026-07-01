-- =============================================================
-- BASE DE DATOS COMPLETA: Gestion_Pedidos
-- Script único - ejecutar completo desde cero
-- SQL Server
-- =============================================================

USE master;
GO

IF EXISTS (SELECT name FROM sys.databases WHERE name = 'Gestion_Pedidos')
    DROP DATABASE Gestion_Pedidos;
GO

CREATE DATABASE Gestion_Pedidos;
GO

USE Gestion_Pedidos;
GO

-- =========================
-- USUARIO PERFIL
-- (+ columna password para autenticación)
-- =========================
CREATE TABLE Usuario_Perfil (
    id_cliente      INT           NOT NULL IDENTITY(1,1),
    tipo_usuario    VARCHAR(20),
    primer_nombre   VARCHAR(20),
    primer_apellido VARCHAR(20),
    segundo_apellido VARCHAR(20),
    email           VARCHAR(39),
    direccion       VARCHAR(50),
    telefono        CHAR(9),
    password        VARCHAR(32)   NOT NULL DEFAULT '',
    PRIMARY KEY(id_cliente)
);

-- =========================
-- CARRITO
-- =========================
CREATE TABLE Carrito (
    id_carrito   INT            NOT NULL IDENTITY(1,1),
    id_cliente   INT            NOT NULL,
    estado       VARCHAR(20),
    precio_total DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    PRIMARY KEY(id_carrito),
    FOREIGN KEY(id_cliente) REFERENCES Usuario_Perfil(id_cliente)
);

-- =========================
-- PRODUCTO
-- =========================
CREATE TABLE Producto (
    id_producto      INT           NOT NULL IDENTITY(1,1),
    nombre_producto  VARCHAR(150)  NOT NULL,
    descripcion      TEXT,
    precio_unitario  DECIMAL(10,2) NOT NULL,
    PRIMARY KEY(id_producto)
);

-- =========================
-- CARRITO OBJETOS
-- =========================
CREATE TABLE Carrito_Objetos (
    id_objeto_carrito INT           NOT NULL IDENTITY(1,1),
    id_producto       INT           NOT NULL,
    id_carrito        INT           NOT NULL,
    cantidad          INT           NOT NULL,
    precio            DECIMAL(10,2) NOT NULL,
    PRIMARY KEY(id_objeto_carrito),
    FOREIGN KEY(id_producto) REFERENCES Producto(id_producto),
    FOREIGN KEY(id_carrito)  REFERENCES Carrito(id_carrito)
);

-- =========================
-- PEDIDO GESTION
-- =========================
CREATE TABLE Pedido_Gestion (
    id_pedido       INT          NOT NULL IDENTITY(1,1),
    id_carrito      INT          NOT NULL,
    pedido_fecha    DATE         NOT NULL,
    fecha_asignada  DATE         NOT NULL,
    hora_asignada   TIME         NOT NULL,
    tiempo_estimado INT,
    estado_pedido   VARCHAR(20),
    PRIMARY KEY(id_pedido),
    FOREIGN KEY(id_carrito) REFERENCES Carrito(id_carrito)
);

-- =========================
-- VEHICULO
-- =========================
CREATE TABLE Vehiculo (
    id_vehiculo     INT           NOT NULL IDENTITY(1,1),
    placa           VARCHAR(10)   NOT NULL,
    marca           VARCHAR(50),
    modelo          VARCHAR(50),
    capacidad_carga DECIMAL(10,2),
    estado_vehiculo VARCHAR(20),
    PRIMARY KEY(id_vehiculo)
);

-- =========================
-- CONDUCTOR
-- =========================
CREATE TABLE Conductor (
    id_conductor    INT         NOT NULL IDENTITY(1,1),
    primer_nombre   VARCHAR(20),
    primer_apellido VARCHAR(20),
    segundo_apellido VARCHAR(20),
    telefono        CHAR(9),
    disponibilidad  VARCHAR(20),
    PRIMARY KEY(id_conductor)
);

-- =========================
-- PEDIDO CONDUCTOR
-- =========================
CREATE TABLE Pedido_Conductor (
    num_asig_cond INT NOT NULL IDENTITY(1,1),
    id_pedido     INT NOT NULL,
    id_conductor  INT NOT NULL,
    PRIMARY KEY(num_asig_cond),
    FOREIGN KEY(id_pedido)    REFERENCES Pedido_Gestion(id_pedido),
    FOREIGN KEY(id_conductor) REFERENCES Conductor(id_conductor)
);

-- =========================
-- PEDIDO VEHICULO
-- =========================
CREATE TABLE Pedido_Vehiculo (
    num_asig_vehi INT NOT NULL IDENTITY(1,1),
    id_pedido     INT NOT NULL,
    id_vehiculo   INT NOT NULL,
    PRIMARY KEY(num_asig_vehi),
    FOREIGN KEY(id_pedido)   REFERENCES Pedido_Gestion(id_pedido),
    FOREIGN KEY(id_vehiculo) REFERENCES Vehiculo(id_vehiculo)
);

-- =========================
-- MEDICION
-- (solo 4 valores fijos)
-- =========================
CREATE TABLE Medicion (
    id_medicion     INT         NOT NULL,
    nombre_medicion VARCHAR(20),
    PRIMARY KEY(id_medicion)
);

-- =========================
-- MATERIA PRIMA
-- =========================
CREATE TABLE Materia_P (
    id_materia_p  INT         NOT NULL IDENTITY(1,1),
    id_medicion   INT         NOT NULL,
    nombre_materia VARCHAR(50),
    stock          DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY(id_materia_p),
    FOREIGN KEY(id_medicion) REFERENCES Medicion(id_medicion)
);

-- =========================
-- MATERIA PEDIDO PLANEACION
-- =========================
CREATE TABLE Materia_P_Planeacion (
    cod_planeacion  INT NOT NULL IDENTITY(1,1),
    id_pedido       INT NOT NULL,
    id_materia_p    INT NOT NULL,
    id_medicion     INT NOT NULL,
    cantidad_materia INT,
    PRIMARY KEY(cod_planeacion),
    FOREIGN KEY(id_pedido)    REFERENCES Pedido_Gestion(id_pedido),
    FOREIGN KEY(id_materia_p) REFERENCES Materia_P(id_materia_p),
    FOREIGN KEY(id_medicion)  REFERENCES Medicion(id_medicion)
);

-- =========================
-- PROVEEDOR IDENTIDAD
-- =========================
CREATE TABLE Proveedor_Identidad (
    id_proveedor        INT          NOT NULL IDENTITY(1,1),
    nombre_proveedor    VARCHAR(150),
    direccion_proveedor VARCHAR(255),
    ruc_proveedor       VARCHAR(20)  NOT NULL,
    PRIMARY KEY(id_proveedor)
);

-- =========================
-- PROVEEDOR SOLICITUDES
-- =========================
CREATE TABLE Proveedor_Solicitudes (
    id_solicitud            INT           NOT NULL IDENTITY(1,1),
    id_materia_p            INT           NOT NULL,
    id_proveedor            INT           NOT NULL,
    id_medicion             INT           NOT NULL,
    cantidad_producto_soli  VARCHAR(50),
    precio_solicitud        DECIMAL(10,2) NOT NULL,
    fecha_solicitado        DATE          NOT NULL,
    fecha_estimada_entrega  DATE,
    estado_solicitud        VARCHAR(50)   NOT NULL,
    PRIMARY KEY(id_solicitud),
    FOREIGN KEY(id_materia_p)  REFERENCES Materia_P(id_materia_p),
    FOREIGN KEY(id_proveedor)  REFERENCES Proveedor_Identidad(id_proveedor),
    FOREIGN KEY(id_medicion)   REFERENCES Medicion(id_medicion)
);

-- =============================================================
-- DATOS INICIALES
-- =============================================================

-- 4 mediciones fijas
INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (1, 'Kilogramos');
INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (2, 'Gramos');
INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (3, 'Litros');
INSERT INTO Medicion (id_medicion, nombre_medicion) VALUES (4, 'Mililitros');

-- Admin por defecto  (email: admin@panaderia.com | contraseña: admin123)
-- Hash MD5 de "admin123" = 0192023a7bbd73250516f069df18b500
INSERT INTO Usuario_Perfil
    (tipo_usuario, primer_nombre, primer_apellido, segundo_apellido,
     email, direccion, telefono, password)
VALUES
    ('admin', 'Super', 'Admin', '',
     'admin@panaderia.com', 'Panaderia Central', '000000000',
     '0192023a7bbd73250516f069df18b500');

-- Carrito inicial del admin (requerido por el sistema)
-- (los clientes crean el suyo al registrarse)

-- Productos de ejemplo
INSERT INTO Producto (nombre_producto, descripcion, precio_unitario)
VALUES ('Pan frances (50 und)', 'Paquete de 50 panes franceses artesanales', 15.00);

INSERT INTO Producto (nombre_producto, descripcion, precio_unitario)
VALUES ('Torta de chocolate', 'Torta de 1 kg con relleno de chocolate', 45.00);

INSERT INTO Producto (nombre_producto, descripcion, precio_unitario)
VALUES ('Ciabatta (12 und)', 'Docena de ciabattas italianas', 22.50);

GO
