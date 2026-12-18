-- Carga exclusiva del perfil salon-demo en una base de desarrollo.
CREATE TABLE IF NOT EXISTS salon_reserva (
 idMesa INT PRIMARY KEY,
 cliente VARCHAR(80) NOT NULL,
 personas INT NOT NULL,
 llegada DATETIME NOT NULL,
 FOREIGN KEY (idMesa) REFERENCES mesa(idMesa)
);
UPDATE persona p LEFT JOIN persona destino ON destino.correo=REPLACE(p.correo,'@brasas.test','@prueba.com')
SET p.correo=REPLACE(p.correo,'@brasas.test','@prueba.com')
WHERE p.correo IN ('mesero@brasas.test','cocina@brasas.test')
AND p.contrasena='SIN_ACCESO_SALON_DEMO' AND destino.idPersona IS NULL;
INSERT INTO rol(codigo,nombre)
SELECT 'MESERO','Mesero' WHERE NOT EXISTS (SELECT 1 FROM rol WHERE codigo='MESERO');
INSERT INTO rol(codigo,nombre)
SELECT 'COCINA','Cocinero' WHERE NOT EXISTS (SELECT 1 FROM rol WHERE codigo='COCINA');

INSERT INTO persona(idRol,nombre,apellido,correo,contrasena)
SELECT r.idRol,r.nombre,'Demo',d.correo,'SIN_ACCESO_SALON_DEMO'
FROM (SELECT 'MESERO' codigo,'mesero@prueba.com' correo
      UNION ALL SELECT 'COCINA','cocina@prueba.com') d
JOIN rol r ON r.codigo=d.codigo
WHERE NOT EXISTS (SELECT 1 FROM persona p WHERE p.correo=d.correo);

INSERT INTO empleado(idPersona,idSede)
SELECT p.idPersona,s.idSede FROM persona p
JOIN (SELECT idSede FROM sede WHERE estado=1 ORDER BY idSede LIMIT 1) s ON 1=1
WHERE p.correo IN ('mesero@prueba.com','cocina@prueba.com')
AND p.contrasena='SIN_ACCESO_SALON_DEMO'
AND NOT EXISTS (SELECT 1 FROM empleado e WHERE e.idPersona=p.idPersona);
