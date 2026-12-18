package com.brasaschicken.service;

import com.brasaschicken.core.PasswordUtil;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final JdbcTemplate jdbc;

    public AdminService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> obtenerDashboard() {
        Map<String, Object> out = new HashMap<>();
        out.put("totalUsuarios", jdbc.queryForObject("SELECT COUNT(*) FROM persona", Integer.class));
        out.put("usuariosActivos", jdbc.queryForObject("SELECT COUNT(*) FROM persona WHERE estado = 1", Integer.class));
        out.put("totalRoles", jdbc.queryForObject("SELECT COUNT(*) FROM rol", Integer.class));
        out.put("sedesOperativas", jdbc.queryForObject("SELECT COUNT(*) FROM sede WHERE estado = 1", Integer.class));
        out.put("totalOperaciones", jdbc.queryForObject("SELECT COUNT(*) FROM operacion", Integer.class));
        out.put("mesasPorSede", jdbc.queryForList(
                "SELECT s.idSede, s.nombre, COUNT(m.idMesa) AS mesas "
                + "FROM sede s LEFT JOIN mesa m ON m.idSede = s.idSede "
                + "GROUP BY s.idSede, s.nombre ORDER BY s.idSede"));
        out.put("eventos", listarAuditoriaGlobal());
        return out;
    }

    public List<Map<String, Object>> listarRoles() {
        return jdbc.queryForList("SELECT idRol, codigo, nombre FROM rol ORDER BY idRol");
    }

    public List<Map<String, Object>> listarUsuarios() {
        String sql = "SELECT p.idPersona, p.idRol, r.codigo AS rolCodigo, r.nombre AS rolNombre, "
                + "p.nombre, p.apellido, p.telefono, p.correo, p.estado, "
                + "e.idEmpleado, e.idSede, COALESCE(s.nombre, 'Todas las sedes') AS nombreSede, "
                + "COALESCE(e.turno, '-') AS turno, "
                + "(COALESCE((SELECT COUNT(*) FROM operacion o WHERE o.idEmpleado = e.idEmpleado), 0) "
                + " + COALESCE((SELECT COUNT(*) FROM operacion o2 INNER JOIN cliente cl ON cl.idCliente = o2.idCliente WHERE cl.idPersona = p.idPersona), 0) "
                + " + COALESCE((SELECT COUNT(*) FROM sesion_caja sc WHERE sc.idCajero = e.idEmpleado), 0) "
                + " + COALESCE((SELECT COUNT(*) FROM operacion_delivery od WHERE od.idEmpleado = e.idEmpleado), 0)) AS totalOperaciones "
                + "FROM persona p "
                + "INNER JOIN rol r ON r.idRol = p.idRol "
                + "LEFT JOIN empleado e ON e.idPersona = p.idPersona "
                + "LEFT JOIN sede s ON s.idSede = e.idSede "
                + "ORDER BY r.idRol, e.idSede, p.idPersona";
        return jdbc.queryForList(sql);
    }

    @Transactional
    public void crearUsuario(int idRol, Integer idSede, String turno, String nombre, String apellido,
            String telefono, String correo, String clave) {
        if (nombre == null || nombre.trim().isEmpty() || apellido == null || apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombres y apellidos son obligatorios.");
        }
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("Correo invalido.");
        }
        if (clave == null || clave.length() < 6) {
            throw new IllegalArgumentException("La contrasena debe tener al menos 6 caracteres.");
        }
        Integer dup = jdbc.queryForObject("SELECT COUNT(*) FROM persona WHERE LOWER(correo) = LOWER(?)", Integer.class, correo.trim());
        if (dup != null && dup > 0) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo.");
        }
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO persona (idRol, nombre, apellido, telefono, correo, contrasena, estado) VALUES (?, ?, ?, ?, ?, ?, 1)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idRol);
            ps.setString(2, nombre.trim());
            ps.setString(3, apellido.trim());
            ps.setString(4, telefono != null ? telefono.trim() : "");
            ps.setString(5, correo.trim().toLowerCase());
            ps.setString(6, PasswordUtil.hash(clave));
            return ps;
        }, kh);
        int idPersona = kh.getKey().intValue();

        String rolCod = jdbc.queryForObject("SELECT codigo FROM rol WHERE idRol = ?", String.class, idRol);
        if (!"CLIENTE".equalsIgnoreCase(rolCod)) {
            String t = "MANANA".equalsIgnoreCase(turno) ? "MANANA" : "TARDE";
            jdbc.update("INSERT INTO empleado (idPersona, idSede, turno) VALUES (?, ?, ?)", idPersona, idSede, t);
        }
    }

    @Transactional
    public void actualizarUsuario(int idPersona, int idRol, Integer idSede, String turno,
            String nombre, String apellido, String telefono, String correo, String nuevaClave) {
        if (nuevaClave != null && !nuevaClave.trim().isEmpty()) {
            jdbc.update("UPDATE persona SET idRol = ?, nombre = ?, apellido = ?, telefono = ?, correo = ?, contrasena = ? WHERE idPersona = ?",
                    idRol, nombre.trim(), apellido.trim(), telefono != null ? telefono.trim() : "", correo.trim().toLowerCase(), PasswordUtil.hash(nuevaClave.trim()), idPersona);
        } else {
            jdbc.update("UPDATE persona SET idRol = ?, nombre = ?, apellido = ?, telefono = ?, correo = ? WHERE idPersona = ?",
                    idRol, nombre.trim(), apellido.trim(), telefono != null ? telefono.trim() : "", correo.trim().toLowerCase(), idPersona);
        }
        Integer empCount = jdbc.queryForObject("SELECT COUNT(*) FROM empleado WHERE idPersona = ?", Integer.class, idPersona);
        String t = "MANANA".equalsIgnoreCase(turno) ? "MANANA" : "TARDE";
        if (empCount != null && empCount > 0) {
            jdbc.update("UPDATE empleado SET idSede = ?, turno = ? WHERE idPersona = ?", idSede, t, idPersona);
        }
    }

    public void cambiarEstadoUsuario(int idPersona, boolean estado) {
        jdbc.update("UPDATE persona SET estado = ? WHERE idPersona = ?", estado ? 1 : 0, idPersona);
    }

    public void cambiarTurnoEmpleado(int idEmpleado, String turno) {
        String t = "MANANA".equalsIgnoreCase(turno) ? "MANANA" : "TARDE";
        jdbc.update("UPDATE empleado SET turno = ? WHERE idEmpleado = ?", t, idEmpleado);
    }

    public String resetearClaveUsuario(int idPersona) {
        String nuevaClave = "bros1234";
        jdbc.update("UPDATE persona SET contrasena = ?, requiereCambioClave = 1 WHERE idPersona = ?", PasswordUtil.hash(nuevaClave), idPersona);
        return nuevaClave;
    }

    @Transactional
    public void eliminarUsuarioSiSinOperaciones(int idPersona) {
        Integer ops = jdbc.queryForObject(
                "SELECT (COALESCE((SELECT COUNT(*) FROM operacion o INNER JOIN empleado e ON e.idEmpleado = o.idEmpleado WHERE e.idPersona = ?), 0) "
                + " + COALESCE((SELECT COUNT(*) FROM operacion o2 INNER JOIN cliente cl ON cl.idCliente = o2.idCliente WHERE cl.idPersona = ?), 0) "
                + " + COALESCE((SELECT COUNT(*) FROM sesion_caja sc INNER JOIN empleado e2 ON e2.idEmpleado = sc.idCajero WHERE e2.idPersona = ?), 0) "
                + " + COALESCE((SELECT COUNT(*) FROM operacion_delivery od INNER JOIN empleado e3 ON e3.idEmpleado = od.idEmpleado WHERE e3.idPersona = ?), 0))",
                Integer.class, idPersona, idPersona, idPersona, idPersona);
        if (ops != null && ops > 0) {
            throw new IllegalArgumentException("No se puede eliminar: el usuario tiene operaciones registradas. Solo puedes bloquearlo (Inactivo).");
        }
        jdbc.update("DELETE FROM persona WHERE idPersona = ?", idPersona);
    }

    public List<Map<String, Object>> listarSedesAdmin() {
        String sql = "SELECT s.idSede, s.nombre, s.ubicacion, s.telefono, s.horario, s.estado, "
                + "COUNT(m.idMesa) AS mesas "
                + "FROM sede s LEFT JOIN mesa m ON m.idSede = s.idSede "
                + "GROUP BY s.idSede, s.nombre, s.ubicacion, s.telefono, s.horario, s.estado "
                + "ORDER BY s.idSede";
        return jdbc.queryForList(sql);
    }

    public void actualizarSede(int idSede, String nombre, String ubicacion, String telefono, String horario, boolean estado) {
        jdbc.update("UPDATE sede SET nombre = ?, ubicacion = ?, telefono = ?, horario = ?, estado = ? WHERE idSede = ?",
                nombre.trim(), ubicacion.trim(), telefono.trim(), horario.trim(), estado ? 1 : 0, idSede);
    }

    public List<Map<String, Object>> listarMesasSede(int idSede) {
        return jdbc.queryForList(
                "SELECT idMesa, idSede, numero, capacidad, estado, comensales FROM mesa WHERE idSede = ? ORDER BY numero",
                idSede);
    }

    public void crearMesaSede(int idSede, int numero, int capacidad) {
        if (numero <= 0 || capacidad <= 0) {
            throw new IllegalArgumentException("El numero de mesa y la capacidad deben ser mayores a 0.");
        }
        Integer existe = jdbc.queryForObject(
                "SELECT COUNT(*) FROM mesa WHERE idSede = ? AND numero = ?", Integer.class, idSede, numero);
        if (existe != null && existe > 0) {
            throw new IllegalArgumentException("Ya existe la mesa #" + numero + " en esta sede.");
        }
        jdbc.update("INSERT INTO mesa (idSede, numero, capacidad, estado, comensales) VALUES (?, ?, ?, 'LIBRE', 0)",
                idSede, numero, capacidad);
    }

    public void eliminarMesaSede(int idMesa) {
        Integer ops = jdbc.queryForObject("SELECT COUNT(*) FROM operacion_mesa WHERE idMesa = ?", Integer.class, idMesa);
        if (ops != null && ops > 0) {
            throw new IllegalArgumentException("No se puede eliminar: la mesa ya tiene historial de operaciones.");
        }
        int rows = jdbc.update("DELETE FROM mesa WHERE idMesa = ? AND estado = 'LIBRE'", idMesa);
        if (rows == 0) {
            throw new IllegalArgumentException("Solo se puede eliminar una mesa en estado LIBRE.");
        }
    }

    public List<Map<String, Object>> listarOperacionesGlobal(Integer idSede, String tipo) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT o.idOperacion, DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt, ");
        sql.append("s.nombre AS nombreSede, o.tipoOperacion, o.estadoOperacion, ");
        sql.append("COALESCE(CONCAT(pe.nombre, ' ', pe.apellido, ' (', r.nombre, ')'), o.nombreCliente, 'Sistema') AS responsable, ");
        sql.append("COALESCE(pr.nombre, '-') AS producto, o.cantidad, o.observacion, ");
        sql.append("COALESCE(o.nombreCliente, '') AS nombreCliente, ");
        sql.append("COALESCE((SELECT GROUP_CONCAT(CONCAT(dp.cantidad, 'x ', p2.nombre) SEPARATOR ', ') ");
        sql.append("FROM pedido ped JOIN detalle_pedido dp ON dp.idPedido = ped.idPedido ");
        sql.append("JOIN producto p2 ON p2.idProducto = dp.idProducto WHERE ped.idOperacion = o.idOperacion), '') AS detalleItems, ");
        sql.append("COALESCE(o.metodoPago, '-') AS metodoPago, o.total ");
        sql.append("FROM operacion o ");
        sql.append("INNER JOIN sede s ON s.idSede = o.idSede ");
        sql.append("LEFT JOIN empleado e ON e.idEmpleado = o.idEmpleado ");
        sql.append("LEFT JOIN persona pe ON pe.idPersona = e.idPersona ");
        sql.append("LEFT JOIN rol r ON r.idRol = pe.idRol ");
        sql.append("LEFT JOIN producto pr ON pr.idProducto = o.idProducto ");
        sql.append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (idSede != null && idSede > 0) {
            sql.append("AND o.idSede = ? ");
            params.add(idSede);
        }
        if (tipo != null && !tipo.trim().isEmpty()) {
            sql.append("AND o.tipoOperacion = ? ");
            params.add(tipo.trim());
        }
        sql.append("ORDER BY o.fechaCreacion DESC, o.idOperacion DESC LIMIT 150");
        return jdbc.queryForList(sql.toString(), params.toArray());
    }

    public List<Map<String, Object>> listarSeries() {
        return jdbc.queryForList("SELECT idSerie, tipoComprobante, serie, ultimoNumero FROM serie_comprobante ORDER BY idSerie");
    }

    @Transactional
    public void actualizarSeries(String serieBoleta, String serieFactura) {
        if (serieBoleta == null || !serieBoleta.trim().matches("^B[0-9]{3}$")) {
            throw new IllegalArgumentException("La serie de boleta debe tener formato B001.");
        }
        if (serieFactura == null || !serieFactura.trim().matches("^F[0-9]{3}$")) {
            throw new IllegalArgumentException("La serie de factura debe tener formato F001.");
        }
        jdbc.update("UPDATE serie_comprobante SET serie = ? WHERE tipoComprobante = 'BOLETA'", serieBoleta.trim());
        jdbc.update("UPDATE serie_comprobante SET serie = ? WHERE tipoComprobante = 'FACTURA'", serieFactura.trim());
    }

    public List<Map<String, Object>> listarAuditoriaGlobal() {
        String sql = "SELECT * FROM ("
                + "SELECT o.fechaCreacion AS fechaOrd, DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "COALESCE(CONCAT(pe.nombre, ' ', pe.apellido), o.nombreCliente, 'Sistema') AS usuario, "
                + "s.nombre AS nombreSede, "
                + "CASE WHEN o.tipoOperacion IN ('INGRESO_TIENDA','AJUSTE_ENCARGADO') "
                + "     THEN CONCAT(o.tipoOperacion, ' · ', COALESCE(pr.nombre, ''), ' (', o.cantidad, ') · ', COALESCE(o.observacion, '')) "
                + "     ELSE CONCAT('Operacion #', o.idOperacion, ' · ', o.tipoOperacion, ' · ', o.estadoOperacion, ' · S/ ', o.total) END AS evento "
                + "FROM operacion o "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "LEFT JOIN empleado e ON e.idEmpleado = o.idEmpleado "
                + "LEFT JOIN persona pe ON pe.idPersona = e.idPersona "
                + "LEFT JOIN producto pr ON pr.idProducto = o.idProducto "
                + "UNION ALL "
                + "SELECT sc.fechaApertura AS fechaOrd, DATE_FORMAT(sc.fechaApertura, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "COALESCE(CONCAT(pe.nombre, ' ', pe.apellido), 'Cajero') AS usuario, s.nombre AS nombreSede, "
                + "CONCAT('Apertura de caja #', sc.idSesionCaja, ' · Fondo S/ ', sc.fondoInicial) AS evento "
                + "FROM sesion_caja sc "
                + "INNER JOIN sede s ON s.idSede = sc.idSede "
                + "LEFT JOIN empleado e ON e.idEmpleado = sc.idCajero "
                + "LEFT JOIN persona pe ON pe.idPersona = e.idPersona "
                + "UNION ALL "
                + "SELECT pg.fecha AS fechaOrd, DATE_FORMAT(pg.fecha, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "'Caja / Web' AS usuario, s.nombre AS nombreSede, "
                + "CONCAT('Pago #', pg.idPago, ' (Op #', pg.idOperacion, ') · ', pg.metodoPago, ' · S/ ', pg.total) AS evento "
                + "FROM pago pg "
                + "INNER JOIN operacion o ON o.idOperacion = pg.idOperacion "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + ") t ORDER BY t.fechaOrd DESC LIMIT 100";
        return jdbc.queryForList(sql);
    }
}
