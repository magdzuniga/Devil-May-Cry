-- 1. Crear y seleccionar la base de datos
DROP DATABASE IF EXISTS devil_may_cry_db;
CREATE DATABASE devil_may_cry_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE devil_may_cry_db;

-- 2. Tabla de Proveedores
CREATE TABLE proveedores (
     codigo VARCHAR(10) NOT NULL,
     nombre_empresa VARCHAR(100) NOT NULL,
     pais_origen VARCHAR(30) NOT NULL,
     numero_telefono VARCHAR(9) NOT NULL,

     PRIMARY KEY (codigo),
     CONSTRAINT chk_proveedor_pais CHECK (pais_origen IN ('Japón', 'Estados Unidos', 'España', 'Chile')),
     CONSTRAINT chk_proveedor_tel CHECK (CHAR_LENGTH(numero_telefono) = 9)
) ENGINE=InnoDB;

-- 3. Tabla de Productos - Opción A: Tabla única con columna 'tipo'
CREATE TABLE productos (
   codigo VARCHAR(10) NOT NULL,
   tipo VARCHAR(10) NOT NULL,
   nombre VARCHAR(120) NOT NULL,
   editorial_o_fabricante VARCHAR(100) NOT NULL,
   precio_base DECIMAL(10, 2) NOT NULL,
   estado VARCHAR(20) NOT NULL DEFAULT 'SOLICITADO',
   proveedor_codigo VARCHAR(10) NOT NULL,

    -- Columnas exclusivas de Manga (NULL si es FIGURA)
   cantidad_tomos INT NULL,
   idioma VARCHAR(20) NULL,

    -- Columnas exclusivas de Figura (NULL si es MANGA)
   altura_cm INT NULL,
   edicion_limitada TINYINT(1) NULL,

   PRIMARY KEY (codigo),
   CONSTRAINT fk_producto_proveedor
       FOREIGN KEY (proveedor_codigo) REFERENCES proveedores(codigo)
           ON UPDATE CASCADE
           ON DELETE RESTRICT,

   CONSTRAINT chk_producto_tipo CHECK (tipo IN ('MANGA', 'FIGURA')),
   CONSTRAINT chk_producto_precio CHECK (precio_base >= 1000 AND precio_base <= 300000),
   CONSTRAINT chk_manga_tomos CHECK (cantidad_tomos IS NULL OR (cantidad_tomos >= 1 AND cantidad_tomos <= 150)),
   CONSTRAINT chk_manga_idioma CHECK (idioma IS NULL OR idioma IN ('español', 'inglés', 'japonés')),
   CONSTRAINT chk_figura_altura CHECK (altura_cm IS NULL OR (altura_cm >= 5 AND altura_cm <= 60))
) ENGINE=InnoDB;

-- =========================================================================
-- 4. DATOS DE PRUEBA INICIALES (Opcional, útil para probar consultas y UI)
-- =========================================================================

INSERT INTO proveedores (codigo, nombre_empresa, pais_origen, numero_telefono) VALUES
   ('PRV-001', 'Shueisha Inc.', 'Japón', '813323061'),
   ('PRV-002', 'Norma Editorial', 'España', '933036820'),
   ('PRV-003', 'Good Smile Company', 'Japón', '813580592'),
   ('PRV-004', 'Panini Chile', 'Chile', '987654321');

INSERT INTO productos (
    codigo, tipo, nombre, editorial_o_fabricante, precio_base, estado, proveedor_codigo,
    cantidad_tomos, idioma, altura_cm, edicion_limitada
) VALUES
  ('MG-0001', 'MANGA', 'Chainsaw Man Box Set', 'Shueisha', 9500.00, 'EN_TIENDA', 'PRV-001', 11, 'japonés', NULL, NULL),
  ('MG-0002', 'MANGA', 'Berserk Maximum', 'Norma Editorial', 14990.00, 'SOLICITADO', 'PRV-002', 20, 'español', NULL, NULL),
  ('FG-0001', 'FIGURA', 'Nendoroid Dante Devil May Cry', 'Good Smile Company', 45000.00, 'EN_TRANSITO', 'PRV-003', NULL, NULL, 10, 1);