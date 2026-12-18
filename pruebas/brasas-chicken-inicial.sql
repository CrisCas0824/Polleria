CREATE DATABASE brasas_chicken
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE brasas_chicken;

-- PARTE 1: PERSONAS

CREATE TABLE rol (
  idRol   INT AUTO_INCREMENT PRIMARY KEY,
  codigo  VARCHAR(20) NOT NULL UNIQUE,
  nombre  VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE sede (
  idSede     INT AUTO_INCREMENT PRIMARY KEY,
  nombre     VARCHAR(60)  NOT NULL UNIQUE,
  ubicacion  VARCHAR(200) NOT NULL,
  telefono   VARCHAR(20)  NOT NULL,
  horario    VARCHAR(30)  NOT NULL,
  estado     TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE persona (
  idPersona            INT AUTO_INCREMENT PRIMARY KEY,
  idRol                INT          NOT NULL,
  nombre               VARCHAR(100) NOT NULL,
  apellido             VARCHAR(100) NOT NULL,
  telefono             VARCHAR(20),
  correo               VARCHAR(150) NOT NULL UNIQUE,
  contrasena           VARCHAR(255) NOT NULL,
  requiereCambioClave  TINYINT(1)   NOT NULL DEFAULT 0,
  estado               TINYINT(1)   NOT NULL DEFAULT 1,
  fechaRegistro        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_persona_rol FOREIGN KEY (idRol) REFERENCES rol(idRol)
) ENGINE=InnoDB;

CREATE TABLE cliente (
  idCliente  INT AUTO_INCREMENT PRIMARY KEY,
  idPersona  INT     NOT NULL UNIQUE,
  dni        CHAR(8) NOT NULL UNIQUE,
  CONSTRAINT fk_cliente_persona FOREIGN KEY (idPersona)
    REFERENCES persona(idPersona) ON DELETE CASCADE,
  CONSTRAINT ck_cliente_dni CHECK (dni REGEXP '^[0-9]{8}$')
) ENGINE=InnoDB;

CREATE TABLE direccion (
  idDireccion      INT AUTO_INCREMENT PRIMARY KEY,
  idCliente        INT          NOT NULL,
  alias            VARCHAR(50)  NOT NULL,
  direccion        VARCHAR(200) NOT NULL,
  referencia       VARCHAR(200),
  esPredeterminado TINYINT(1)   NOT NULL DEFAULT 0,
  estado           TINYINT(1)   NOT NULL DEFAULT 1,
  CONSTRAINT fk_direccion_cliente FOREIGN KEY (idCliente)
    REFERENCES cliente(idCliente) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE empleado (
  idEmpleado   INT AUTO_INCREMENT PRIMARY KEY,
  idPersona    INT NOT NULL UNIQUE,
  idSede       INT NULL,
  turno        ENUM('MANANA','TARDE') NOT NULL DEFAULT 'TARDE',
  fechaIngreso DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_empleado_persona FOREIGN KEY (idPersona)
    REFERENCES persona(idPersona) ON DELETE CASCADE,
  CONSTRAINT fk_empleado_sede FOREIGN KEY (idSede) REFERENCES sede(idSede)
) ENGINE=InnoDB;



-- PARTE 2: SERVICIOS

CREATE TABLE categoria (
  idCategoria INT AUTO_INCREMENT PRIMARY KEY,
  nombre      VARCHAR(100) NOT NULL UNIQUE,
  estado      TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE producto (
  idProducto  INT AUTO_INCREMENT PRIMARY KEY,
  idCategoria INT           NOT NULL,
  nombre      VARCHAR(100)  NOT NULL UNIQUE,
  descripcion VARCHAR(255),
  precio      DECIMAL(10,2) NOT NULL,
  imagen      VARCHAR(255),
  stockMinimo INT           NOT NULL DEFAULT 5,
  estado      TINYINT(1)    NOT NULL DEFAULT 1,
  CONSTRAINT fk_producto_categoria FOREIGN KEY (idCategoria)
    REFERENCES categoria(idCategoria),
  CONSTRAINT ck_producto CHECK (precio > 0 AND stockMinimo >= 0)
) ENGINE=InnoDB;

CREATE TABLE stock_sede (
  idSede      INT NOT NULL,
  idProducto  INT NOT NULL,
  stockActual INT NOT NULL DEFAULT 0,
  disponible  TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (idSede, idProducto),
  CONSTRAINT fk_stock_sede FOREIGN KEY (idSede) REFERENCES sede(idSede),
  CONSTRAINT fk_stock_producto FOREIGN KEY (idProducto)
    REFERENCES producto(idProducto),
  CONSTRAINT ck_stock CHECK (stockActual >= 0)
) ENGINE=InnoDB;

CREATE TABLE promocion (
  idPromocion         INT AUTO_INCREMENT PRIMARY KEY,
  idProducto          INT           NOT NULL,
  nombre              VARCHAR(100)  NOT NULL,
  descuentoPorcentaje DECIMAL(5,2)  NOT NULL,
  fechaInicio         DATE          NOT NULL,
  fechaFin            DATE          NOT NULL,
  activa              TINYINT(1)    NOT NULL DEFAULT 1,
  CONSTRAINT fk_promocion_producto FOREIGN KEY (idProducto)
    REFERENCES producto(idProducto),
  CONSTRAINT ck_promocion CHECK (descuentoPorcentaje > 0
    AND descuentoPorcentaje <= 100 AND fechaInicio <= fechaFin)
) ENGINE=InnoDB;

CREATE TABLE mesa (
  idMesa     INT AUTO_INCREMENT PRIMARY KEY,
  idSede     INT NOT NULL,
  numero     INT NOT NULL,
  capacidad  INT NOT NULL DEFAULT 4,
  estado     ENUM('LIBRE','RESERVADA') NOT NULL DEFAULT 'LIBRE',
  comensales INT NOT NULL DEFAULT 0,
  idEmpleado INT NULL,
  UNIQUE KEY uq_mesa_sede_numero (idSede, numero),
  CONSTRAINT fk_mesa_sede FOREIGN KEY (idSede) REFERENCES sede(idSede),
  CONSTRAINT fk_mesa_mesero FOREIGN KEY (idEmpleado)
    REFERENCES empleado(idEmpleado) ON DELETE SET NULL,
  CONSTRAINT ck_mesa CHECK (capacidad > 0 AND comensales >= 0)
) ENGINE=InnoDB;









CREATE TABLE sesion_caja (
  idSesionCaja     INT AUTO_INCREMENT PRIMARY KEY,
  idSede           INT NOT NULL,
  idCajero         INT NOT NULL,
  abierta          TINYINT(1)    NOT NULL DEFAULT 1,
  fondoInicial     DECIMAL(10,2) NOT NULL DEFAULT 0,
  fechaApertura    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fechaCierre      DATETIME NULL,
  efectivoEsperado DECIMAL(10,2) NULL,
  efectivoContado  DECIMAL(10,2) NULL,
  cajaAbiertaUnica INT GENERATED ALWAYS AS (IF(abierta = 1, idSede, NULL)) STORED,
  UNIQUE KEY uq_una_caja_abierta (cajaAbiertaUnica),
  CONSTRAINT fk_caja_sede FOREIGN KEY (idSede) REFERENCES sede(idSede),
  CONSTRAINT fk_caja_cajero FOREIGN KEY (idCajero) REFERENCES empleado(idEmpleado),
  CONSTRAINT ck_caja CHECK (fondoInicial >= 0)
) ENGINE=InnoDB;

CREATE TABLE operacion (
  idOperacion      INT AUTO_INCREMENT PRIMARY KEY,
  idSede           INT NOT NULL,
  idEmpleado       INT NULL,
  tipoOperacion    ENUM('SALON','DELIVERY','RECOJO','INGRESO_TIENDA','AJUSTE_ENCARGADO') NOT NULL,
  estadoOperacion  ENUM('ABIERTA','PAGADA','ANULADA','REGISTRADA') NOT NULL DEFAULT 'ABIERTA',
  fechaCreacion    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  idCliente        INT NULL,
  nombreCliente    VARCHAR(100) NULL,
  metodoPago       ENUM('EFECTIVO','YAPE','PLIN','TARJETA') NULL,
  cuentaSolicitada TINYINT(1) NOT NULL DEFAULT 0,
  total            DECIMAL(10,2) NOT NULL DEFAULT 0,
  idProducto       INT NULL,
  cantidad         INT NULL,
  observacion      VARCHAR(200) NULL,
  KEY ix_operacion_sede_fecha (idSede, fechaCreacion),
  KEY ix_operacion_sede_estado (idSede, estadoOperacion),
  KEY ix_operacion_stock (idSede, idProducto),
  CONSTRAINT fk_operacion_sede FOREIGN KEY (idSede) REFERENCES sede(idSede),
  CONSTRAINT fk_operacion_empleado FOREIGN KEY (idEmpleado)
    REFERENCES empleado(idEmpleado) ON DELETE SET NULL,
  CONSTRAINT fk_operacion_cliente FOREIGN KEY (idCliente) REFERENCES cliente(idCliente),
  CONSTRAINT fk_operacion_stock FOREIGN KEY (idSede, idProducto)
    REFERENCES stock_sede(idSede, idProducto),
  CONSTRAINT ck_operacion_total CHECK (total >= 0),
  CONSTRAINT ck_operacion_tipo CHECK (
    (tipoOperacion IN ('SALON','DELIVERY','RECOJO')
      AND estadoOperacion IN ('ABIERTA','PAGADA','ANULADA')
      AND metodoPago IS NOT NULL
      AND idProducto IS NULL AND cantidad IS NULL AND observacion IS NULL)
    OR
    (tipoOperacion IN ('INGRESO_TIENDA','AJUSTE_ENCARGADO')
      AND estadoOperacion = 'REGISTRADA'
      AND idProducto IS NOT NULL AND cantidad IS NOT NULL AND cantidad <> 0
      AND (tipoOperacion = 'AJUSTE_ENCARGADO' OR cantidad > 0)
      AND COALESCE(CHAR_LENGTH(observacion), 0) >= 4
      AND idCliente IS NULL AND nombreCliente IS NULL AND metodoPago IS NULL
      AND cuentaSolicitada = 0 AND total = 0))
) ENGINE=InnoDB;

CREATE TABLE operacion_mesa (
  idOperacion INT NOT NULL,
  idMesa      INT NOT NULL,
  PRIMARY KEY (idOperacion, idMesa),
  CONSTRAINT fk_om_operacion FOREIGN KEY (idOperacion) REFERENCES operacion(idOperacion) ON DELETE CASCADE,
  CONSTRAINT fk_om_mesa FOREIGN KEY (idMesa) REFERENCES mesa(idMesa)
) ENGINE=InnoDB;

CREATE TABLE pedido (
  idPedido            INT AUTO_INCREMENT PRIMARY KEY,
  idOperacion         INT NOT NULL,
  estadoPedido        ENUM('PENDIENTE','PREPARANDO','LISTO','ENTREGADO','ANULADO')
                      NOT NULL DEFAULT 'PENDIENTE',
  fechaCreacion       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  servidoEnMesa       TINYINT(1) NOT NULL DEFAULT 0,
  notificadoCocina    TINYINT(1) NOT NULL DEFAULT 0,
  motivoAnulacion     VARCHAR(200) NULL,
  fechaAnulacion      DATETIME NULL,
  idEmpleadoAnulacion INT NULL,
  KEY ix_pedido_operacion (idOperacion),
  KEY ix_pedido_estado (estadoPedido, fechaCreacion),
  CONSTRAINT fk_pedido_operacion FOREIGN KEY (idOperacion) REFERENCES operacion(idOperacion),
  CONSTRAINT fk_pedido_anula FOREIGN KEY (idEmpleadoAnulacion)
    REFERENCES empleado(idEmpleado) ON DELETE SET NULL,
  CONSTRAINT ck_pedido_anulacion CHECK (estadoPedido <> 'ANULADO'
    OR (COALESCE(CHAR_LENGTH(motivoAnulacion), 0) >= 8 AND fechaAnulacion IS NOT NULL))
) ENGINE=InnoDB;

CREATE TABLE detalle_pedido (
  idDetallePedido     INT AUTO_INCREMENT PRIMARY KEY,
  idPedido            INT NOT NULL,
  idProducto          INT NOT NULL,
  cantidad            INT NOT NULL,
  precioUnitario      DECIMAL(10,2) NOT NULL,
  subtotal            DECIMAL(10,2) GENERATED ALWAYS AS (cantidad * precioUnitario) STORED,
  notaCocina          VARCHAR(200),
  cremasSeleccionadas VARCHAR(150),
  CONSTRAINT fk_dp_pedido FOREIGN KEY (idPedido) REFERENCES pedido(idPedido),
  CONSTRAINT fk_dp_producto FOREIGN KEY (idProducto) REFERENCES producto(idProducto),
  CONSTRAINT ck_dp CHECK (cantidad > 0 AND precioUnitario >= 0)
) ENGINE=InnoDB;

CREATE TABLE operacion_delivery (
  idOperacion      INT PRIMARY KEY,
  idEmpleado       INT NULL,
  estadoDelivery   ENUM('SIN_ASIGNAR','ASIGNADO','EN_RUTA','ENTREGADO')
                   NOT NULL DEFAULT 'SIN_ASIGNAR',
  direccionDestino VARCHAR(200) NOT NULL,
  referencia       VARCHAR(200),
  telefonoContacto VARCHAR(20)  NOT NULL,
  costoEnvio       DECIMAL(10,2) NOT NULL DEFAULT 5.00,
  horaSalida       DATETIME NULL,
  horaEntrega      DATETIME NULL,
  liquidadoEnCaja  TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_od_operacion FOREIGN KEY (idOperacion) REFERENCES operacion(idOperacion),
  CONSTRAINT fk_od_repartidor FOREIGN KEY (idEmpleado) REFERENCES empleado(idEmpleado),
  CONSTRAINT ck_od CHECK (costoEnvio >= 0)
) ENGINE=InnoDB;

CREATE TABLE pago (
  idPago            INT AUTO_INCREMENT PRIMARY KEY,
  idOperacion       INT NOT NULL,
  idSesionCaja      INT NULL,
  fecha             DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  metodoPago        ENUM('EFECTIVO','YAPE','PLIN','TARJETA') NOT NULL,
  total             DECIMAL(10,2) NOT NULL,
  montoRecibido     DECIMAL(10,2) NULL,
  codigoTransaccion CHAR(6) NULL,
  capturaPago VARCHAR(255) NULL,
  estado            ENUM('COBRADO','ANULADO') NOT NULL DEFAULT 'COBRADO',
  KEY ix_pago_operacion (idOperacion),
  KEY ix_pago_sesion (idSesionCaja),
  CONSTRAINT fk_pago_operacion FOREIGN KEY (idOperacion) REFERENCES operacion(idOperacion),
  CONSTRAINT fk_pago_caja FOREIGN KEY (idSesionCaja) REFERENCES sesion_caja(idSesionCaja),
  CONSTRAINT ck_pago CHECK (total > 0
    AND (montoRecibido IS NULL OR montoRecibido >= total)
    AND (codigoTransaccion IS NULL OR codigoTransaccion REGEXP '^[0-9]{6}$'))
) ENGINE=InnoDB;

CREATE TABLE serie_comprobante (
  idSerie         INT AUTO_INCREMENT PRIMARY KEY,
  tipoComprobante ENUM('BOLETA','FACTURA') NOT NULL UNIQUE,
  serie           CHAR(4) NOT NULL,
  ultimoNumero    INT UNSIGNED NOT NULL DEFAULT 0,
  CONSTRAINT ck_serie CHECK (
    (tipoComprobante = 'BOLETA'  AND serie REGEXP '^B[0-9]{3}$') OR
    (tipoComprobante = 'FACTURA' AND serie REGEXP '^F[0-9]{3}$'))
) ENGINE=InnoDB;

CREATE TABLE comprobante_pago (
  idComprobante   INT AUTO_INCREMENT PRIMARY KEY,
  idPago          INT NOT NULL UNIQUE,
  tipoComprobante ENUM('BOLETA','FACTURA') NOT NULL,
  serie           CHAR(4) NOT NULL,
  numero          INT UNSIGNED NOT NULL,
  docCliente      VARCHAR(11) NULL,
  fechaEmision    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  subtotal        DECIMAL(10,2) NOT NULL,
  igv             DECIMAL(10,2) NOT NULL,
  total           DECIMAL(10,2) NOT NULL,
  estado          ENUM('EMITIDO','ANULADO') NOT NULL DEFAULT 'EMITIDO',
  UNIQUE KEY uq_comprobante (serie, numero),
  CONSTRAINT fk_comp_pago FOREIGN KEY (idPago) REFERENCES pago(idPago),
  CONSTRAINT ck_comp_doc CHECK (
    (tipoComprobante = 'FACTURA' AND docCliente REGEXP '^[0-9]{11}$') OR
    (tipoComprobante = 'BOLETA'  AND (docCliente IS NULL OR docCliente REGEXP '^[0-9]{8}$'))),
  CONSTRAINT ck_comp_igv CHECK (ABS(subtotal + igv - total) < 0.02)
) ENGINE=InnoDB;
INSERT INTO sede(idSede,nombre,ubicacion,telefono,horario)
VALUES (1,'Salón de práctica','Lima','000000000','12:00 - 22:00');
INSERT INTO mesa(idSede,numero,capacidad) VALUES
(1,1,2),(1,2,2),(1,3,2),(1,4,2),(1,5,4),(1,6,4),
(1,7,4),(1,8,4),(1,9,4),(1,10,4),(1,11,6),(1,12,6);
INSERT INTO categoria(idCategoria,nombre) VALUES (1,'Pollos'),(2,'Bebidas'),(3,'Guarniciones');
INSERT INTO producto(idCategoria,nombre,precio) VALUES
(1,'Cuarto de pollo con papas',19),(1,'Medio pollo con papas',35),(1,'Pollo entero',64),
(2,'Chicha morada',12),(2,'Limonada',11),(3,'Papas fritas',10),(3,'Ensalada fresca',8.50);
INSERT INTO stock_sede(idSede,idProducto,stockActual) SELECT 1,idProducto,50 FROM producto;
INSERT INTO rol(codigo,nombre) VALUES ('CAJERO','Cajero');
INSERT INTO persona(idRol,nombre,apellido,correo,contrasena)
VALUES (1,'Caja','Práctica','caja@example.invalid','SIN_ACCESO');
INSERT INTO empleado(idPersona,idSede) VALUES(1,1);
INSERT INTO serie_comprobante(tipoComprobante,serie) VALUES ('BOLETA','B001'),('FACTURA','F001');
