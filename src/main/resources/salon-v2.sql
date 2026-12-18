CREATE TABLE IF NOT EXISTS salon_reserva (
 idMesa INT PRIMARY KEY,
 cliente VARCHAR(80) NOT NULL,
 personas INT NOT NULL,
 llegada DATETIME NOT NULL,
 FOREIGN KEY (idMesa) REFERENCES mesa(idMesa)
);
CREATE TABLE IF NOT EXISTS salon_pedido (
 idPedido INT PRIMARY KEY, origen INT NULL, descontado BOOLEAN NOT NULL DEFAULT FALSE,
 entregado DATETIME NULL,
 FOREIGN KEY(idPedido) REFERENCES pedido(idPedido), FOREIGN KEY(origen) REFERENCES mesa(idMesa)
);
CREATE TABLE IF NOT EXISTS salon_atencion (
 idOperacion INT, idMesa INT, personas INT NOT NULL, mesero INT,
 PRIMARY KEY(idOperacion,idMesa), FOREIGN KEY(idOperacion) REFERENCES operacion(idOperacion),
 FOREIGN KEY(idMesa) REFERENCES mesa(idMesa), FOREIGN KEY(mesero) REFERENCES empleado(idEmpleado)
);
CREATE TABLE IF NOT EXISTS salon_agenda (
 idEvento INT PRIMARY KEY AUTO_INCREMENT, idMesa INT NOT NULL, cliente VARCHAR(80) NOT NULL,
 telefono VARCHAR(20), personas INT NOT NULL, llegada DATETIME NOT NULL, accion VARCHAR(24) NOT NULL,
 empleado INT NOT NULL, registrado DATETIME DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(idMesa) REFERENCES mesa(idMesa), FOREIGN KEY(empleado) REFERENCES empleado(idEmpleado)
);
INSERT IGNORE INTO salon_pedido(idPedido,origen)
SELECT p.idPedido,MIN(om.idMesa) FROM pedido p JOIN operacion o USING(idOperacion)
JOIN operacion_mesa om USING(idOperacion) WHERE o.tipoOperacion='SALON' AND o.estadoOperacion='ABIERTA'
GROUP BY p.idPedido;
