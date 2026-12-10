-- ============================================================================
-- SelloCraft - script de creación y datos ficticios
-- Compatible con OrdenSelloDao y ConexionBDD (jdbc:mysql://localhost:3306/sellocraft).
-- El DAO usa estos nombres: id_comprador, id_orden y el orden de columnas
-- indicado más abajo (accede a los resultados por posición).
-- ============================================================================
CREATE DATABASE IF NOT EXISTS sellocraft CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE sellocraft;

-- 1. Comprador (entidad relacionada C4)
CREATE TABLE comprador (
    id_comprador INT AUTO_INCREMENT PRIMARY KEY,
    codigo       VARCHAR(20)  NOT NULL UNIQUE,
    nombre       VARCHAR(100) NOT NULL,
    correo       VARCHAR(120) NOT NULL
);

-- 2. Tabla base OrdenSello (clase abstracta; C1, C5, C6)
--    Orden de columnas esperado por el DAO: id, codigo, tipo, descripcion, cantidad, estado, comprador
CREATE TABLE orden_sello (
    id_orden          INT AUTO_INCREMENT PRIMARY KEY,
    codigo            VARCHAR(20)  NOT NULL UNIQUE,
    tipo              VARCHAR(30)  NOT NULL,
    descripcion       VARCHAR(200) NOT NULL,
    cantidad_unidades INT          NOT NULL,
    estado            VARCHAR(30)  NOT NULL,
    id_comprador      INT          NOT NULL,

    CONSTRAINT chk_cantidad CHECK (cantidad_unidades BETWEEN 1 AND 100),
    CONSTRAINT chk_estado   CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT chk_tipo     CHECK (tipo IN ('SelloManual', 'SelloAutomatico')),
    CONSTRAINT fk_orden_comprador
        FOREIGN KEY (id_comprador) REFERENCES comprador(id_comprador)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- 3. Subtipo SelloManual (orden: id_orden, caracteres, material)
CREATE TABLE sello_manual (
    id_orden   INT PRIMARY KEY,
    caracteres INT         NOT NULL,
    material   VARCHAR(30) NOT NULL,

    CONSTRAINT chk_caracteres CHECK (caracteres BETWEEN 1 AND 500),
    CONSTRAINT chk_material   CHECK (material IN ('goma', 'polímero')),
    CONSTRAINT fk_manual_orden
        FOREIGN KEY (id_orden) REFERENCES orden_sello(id_orden)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- 4. Subtipo SelloAutomatico (orden: id_orden, tamano, tinta)
CREATE TABLE sello_automatico (
    id_orden INT PRIMARY KEY,
    tamano   VARCHAR(30) NOT NULL,
    tinta    VARCHAR(30) NOT NULL,

    CONSTRAINT chk_tamano CHECK (tamano IN ('pequeño', 'grande')),
    CONSTRAINT chk_tinta  CHECK (tinta IN ('negra', 'color')),
    CONSTRAINT fk_automatico_orden
        FOREIGN KEY (id_orden) REFERENCES orden_sello(id_orden)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);


-- Datos ficticios de prueba 

INSERT INTO comprador (codigo, nombre, correo) VALUES
('ENT-0001', 'Libreria El Bosque Ficticio', 'contacto@elbosqueficticio.cl'),
('ENT-0002', 'Estudio Creativo Sur', 'ventas@creativosur.cl');

-- SEL-0001 | SelloManual, 2 unidades, 10 caracteres, polímero = $3.000
INSERT INTO orden_sello (codigo, tipo, descripcion, cantidad_unidades, estado, id_comprador)
VALUES ('SEL-0001', 'SelloManual', 'Sello timbre comercial logo', 2, 'Pendiente', 1);
INSERT INTO sello_manual (id_orden, caracteres, material) VALUES (1, 10, 'polímero');

-- SEL-0002 | SelloAutomatico, 3 unidades, grande, color = $12.000
INSERT INTO orden_sello (codigo, tipo, descripcion, cantidad_unidades, estado, id_comprador)
VALUES ('SEL-0002', 'SelloAutomatico', 'Sello fecha y firma oficina', 3, 'En proceso', 2);
INSERT INTO sello_automatico (id_orden, tamano, tinta) VALUES (2, 'grande', 'color');

-- SEL-0003 | Finalizada (prueba del estilo I2 y de que no cuenta en el límite R3)
INSERT INTO orden_sello (codigo, tipo, descripcion, cantidad_unidades, estado, id_comprador)
VALUES ('SEL-0003', 'SelloManual', 'Sello pagado bodega', 1, 'Finalizada', 1);
INSERT INTO sello_manual (id_orden, caracteres, material) VALUES (3, 6, 'goma');
