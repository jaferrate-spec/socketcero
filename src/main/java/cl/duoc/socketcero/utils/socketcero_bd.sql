-- DROP DATABASE IF EXISTS socketcero; -- USAR SOLO PARA TESTEO
CREATE DATABASE IF NOT EXISTS socketcero;
USE socketcero;

CREATE TABLE proveedor (
   rut_proveedor varchar(16) primary key not null,
   razon_social varchar(80) not null,
   telefono_contacto int not null
);

CREATE TABLE socketcero.componente (
    codigo_componente varchar(7) primary key,
    nombre varchar(30) not null,
    marca varchar(20) not null,
    precio double not null,
    stock int not null check (stock >= 0),
    fecha_lanzamiento DATE not null,
    estado ENUM('INGRESADO', 'REVISION', 'DISPONIBLE', 'VENDIDO') DEFAULT 'REVISION',
    rut_proveedor varchar(16) not null,
    FOREIGN KEY (rut_proveedor) REFERENCES proveedor(rut_proveedor)
);

CREATE TABLE socketcero.procesador (
    codigo_componente varchar(7) primary key,
    frecuencia_mhz double not null check (frecuencia_mhz >= 512),
    cantidad_nucleos int not null,
    socket varchar(20) not null,
    FOREIGN KEY (codigo_componente) REFERENCES componente(codigo_componente) ON DELETE CASCADE
);

CREATE TABLE socketcero.placa_madre (
    codigo_componente varchar(7) primary key,
    socket varchar(20) not null,
    tipo_memoria ENUM('DDR1', 'DDR2', 'DDR3', 'DDR4', 'DDR5') not null,
    tamanio ENUM('ATX', 'MICRO-ATX', 'MINI-ITX', 'E-ATX') not null,
    FOREIGN KEY (codigo_componente) REFERENCES componente(codigo_componente) ON DELETE CASCADE
);

CREATE TABLE socketcero.tarjeta_grafica (
    codigo_componente varchar(7) primary key,
    vram double not null check (vram > 0),
    consumo_mw double not null check (consumo_mw > 0),
    interfaz ENUM('PCIe 3.0 x16', 'PCIe 4.0 x16', 'PCIe 5.0 x16')not null,
    FOREIGN KEY (codigo_componente) REFERENCES componente(codigo_componente) ON DELETE CASCADE
);

CREATE TABLE socketcero.memoria_ram (
    codigo_componente varchar(7) primary key,
    capacidad_gb double not null check (capacidad_gb >= 1),
    velocidad_mhz double not null check (velocidad_mhz >= 512),
    tipo_memoria ENUM('DDR1', 'DDR2', 'DDR3', 'DDR4', 'DDR5') not null,
    FOREIGN KEY (codigo_componente) REFERENCES componente(codigo_componente) ON DELETE CASCADE
);

-- datos de prueba
-- proveedor inicial
INSERT INTO proveedor VALUES ('100690670-2', 'Chile Hardware Imports', 920563027);

-- procesador
INSERT INTO componente VALUES ('CPU-001', 'Ryzen 5 5500', 'AMD', 100000, 3, '2022-07-20', 'DISPONIBLE', '100690670-2');
INSERT INTO procesador VALUES ('CPU-001', 4200, 6, 'AM4');

-- placa madre
INSERT INTO componente VALUES ('MBD-001', 'A520 M K V2', 'GIGABYTE', 55000, 2, '2022-10-25', 'DISPONIBLE', '100690670-2');
INSERT INTO placa_madre VALUES ('MBD-001', 'AM4', 'DDR4', 'MICRO-ATX');

-- tarjeta grafica
INSERT INTO componente VALUES ('GPU-001', 'RX 6600', 'AMD', 250000, 3, '2022-01-13', 'DISPONIBLE', '100690670-2');
INSERT INTO tarjeta_grafica VALUES ('GPU-001', 8, 75, 'PCIe 4.0 x16');

-- memorias ram
INSERT INTO componente VALUES ('RAM-001', 'Kingston Fury DDR4', 'Kingston', 75000, 10, '2018-12-03', 'REVISION', '100690670-2');
INSERT INTO memoria_ram VALUES ('RAM-001', 8, 2400, 'DDR4');