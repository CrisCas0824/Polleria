package com.brasaschicken.service;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoDeliveryService {

    private final JdbcTemplate jdbc;

    public PedidoDeliveryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> listarDespachos(int idSede) {
        String sql = "SELECT od.idOperacion AS idDelivery, od.idOperacion AS idPedido, o.idSede, s.nombre AS nombreSede, "
                + "COALESCE(o.nombreCliente, 'Cliente web') AS cliente, od.direccionDestino, od.referencia, "
                + "od.telefonoContacto, od.costoEnvio, o.total, o.metodoPago, od.estadoDelivery, "
                + "od.idEmpleado, CONCAT(pe.nombre, ' ', pe.apellido) AS repartidor, "
                + "DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt "
                + "FROM operacion_delivery od "
                + "INNER JOIN operacion o ON o.idOperacion = od.idOperacion "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "LEFT JOIN empleado e ON e.idEmpleado = od.idEmpleado "
                + "LEFT JOIN persona pe ON pe.idPersona = e.idPersona "
                + "WHERE o.idSede = ? AND o.estadoOperacion <> 'ANULADA' "
                + "ORDER BY FIELD(od.estadoDelivery, 'SIN_ASIGNAR', 'ASIGNADO', 'EN_RUTA', 'ENTREGADO'), o.fechaCreacion DESC";
        return jdbc.queryForList(sql, idSede);
    }

    public List<Map<String, Object>> listarRepartidores(int idSede) {
        String sql = "SELECT e.idEmpleado, e.idSede, CONCAT(p.nombre, ' ', p.apellido) AS nombreCompleto, e.turno "
                + "FROM empleado e "
                + "INNER JOIN persona p ON p.idPersona = e.idPersona "
                + "INNER JOIN rol r ON r.idRol = p.idRol "
                + "WHERE (r.codigo = 'REPARTIDOR' OR r.nombre = 'Repartidor') AND e.idSede = ? AND p.estado = 1 "
                + "ORDER BY p.nombre";
        return jdbc.queryForList(sql, idSede);
    }

    public Map<String, Object> obtenerPrimerRepartidorSede(int idSede) {
        List<Map<String, Object>> reps = listarRepartidores(idSede);
        if (!reps.isEmpty()) {
            return reps.get(0);
        }
        return Map.of("idEmpleado", 6, "nombreCompleto", "Repartidor");
    }

    public List<Map<String, Object>> listarEntregasRepartidor(int idEmpleado) {
        String sql = "SELECT od.idOperacion AS idDelivery, od.idOperacion AS idPedido, "
                + "CONCAT('BC-', LPAD(od.idOperacion, 6, '0')) AS codigo, "
                + "o.idSede, s.nombre AS nombreSede, "
                + "COALESCE(o.nombreCliente, 'Cliente web') AS cliente, "
                + "od.direccionDestino, od.referencia, od.telefonoContacto, od.costoEnvio, "
                + "o.total, o.metodoPago, od.estadoDelivery, od.liquidadoEnCaja, "
                + "DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "DATE_FORMAT(od.horaSalida, '%H:%i') AS horaSalidaFmt, "
                + "DATE_FORMAT(od.horaEntrega, '%H:%i') AS horaEntregaFmt "
                + "FROM operacion_delivery od "
                + "INNER JOIN operacion o ON o.idOperacion = od.idOperacion "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "WHERE od.idEmpleado = ? AND o.estadoOperacion <> 'ANULADA' "
                + "ORDER BY FIELD(od.estadoDelivery, 'EN_RUTA', 'ASIGNADO', 'ENTREGADO'), o.fechaCreacion DESC";
        return jdbc.queryForList(sql, idEmpleado);
    }

    @Transactional
    public void asignarRepartidor(int idOperacion, int idEmpleado) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT od.estadoDelivery, o.idSede FROM operacion_delivery od INNER JOIN operacion o ON o.idOperacion = od.idOperacion WHERE od.idOperacion = ?",
                idOperacion);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("No existe el despacho #" + idOperacion);
        }
        int idSedeDespacho = ((Number) rows.get(0).get("idSede")).intValue();
        List<Map<String, Object>> rep = jdbc.queryForList(
                "SELECT e.idSede, r.codigo, r.nombre AS rol FROM empleado e "
                + "INNER JOIN persona p ON p.idPersona = e.idPersona "
                + "INNER JOIN rol r ON r.idRol = p.idRol WHERE e.idEmpleado = ?",
                idEmpleado);
        if (rep.isEmpty() || (!"REPARTIDOR".equals(rep.get(0).get("codigo")) && !"Repartidor".equals(rep.get(0).get("rol")))) {
            throw new IllegalArgumentException("El empleado seleccionado no tiene rol Repartidor.");
        }
        if (((Number) rep.get(0).get("idSede")).intValue() != idSedeDespacho) {
            throw new IllegalArgumentException("El repartidor debe pertenecer a la misma sede del despacho.");
        }
        jdbc.update("UPDATE operacion_delivery SET idEmpleado = ?, estadoDelivery = 'ASIGNADO' WHERE idOperacion = ?",
                idEmpleado, idOperacion);
    }

    @Transactional
    public void cambiarEstadoDelivery(int idOperacion, String nuevoEstado, BigDecimal montoRecibido) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT od.estadoDelivery, o.metodoPago, o.total FROM operacion_delivery od "
                + "INNER JOIN operacion o ON o.idOperacion = od.idOperacion WHERE od.idOperacion = ?",
                idOperacion);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("No existe el despacho #" + idOperacion);
        }
        String actual = rows.get(0).get("estadoDelivery").toString();
        String metodoPago = rows.get(0).get("metodoPago") != null ? rows.get(0).get("metodoPago").toString() : "EFECTIVO";
        BigDecimal total = new BigDecimal(rows.get(0).get("total").toString());

        if ("ASIGNADO".equals(actual) && "EN_RUTA".equals(nuevoEstado)) {
            jdbc.update("UPDATE operacion_delivery SET estadoDelivery = 'EN_RUTA', horaSalida = NOW() WHERE idOperacion = ?", idOperacion);
            jdbc.update("UPDATE pedido SET estadoPedido = 'PREPARANDO' WHERE idOperacion = ?", idOperacion);
        } else if ("EN_RUTA".equals(actual) && "ENTREGADO".equals(nuevoEstado)) {
            if ("EFECTIVO".equals(metodoPago)) {
                BigDecimal recibido = montoRecibido != null ? montoRecibido : total;
                if (recibido.compareTo(total) < 0) {
                    throw new IllegalArgumentException("El monto recibido (S/ " + recibido + ") no puede ser menor al total (S/ " + total + ").");
                }
                Integer existePago = jdbc.queryForObject("SELECT COUNT(*) FROM pago WHERE idOperacion = ? AND estado = 'COBRADO'", Integer.class, idOperacion);
                if (existePago != null && existePago > 0) {
                    jdbc.update("UPDATE pago SET montoRecibido = ? WHERE idOperacion = ? AND estado = 'COBRADO'", recibido, idOperacion);
                } else {
                    jdbc.update("INSERT INTO pago (idOperacion, metodoPago, total, montoRecibido, estado) VALUES (?, 'EFECTIVO', ?, ?, 'COBRADO')",
                            idOperacion, total, recibido);
                }
            }
            jdbc.update("UPDATE operacion_delivery SET estadoDelivery = 'ENTREGADO', horaEntrega = NOW() WHERE idOperacion = ?", idOperacion);
            jdbc.update("UPDATE pedido SET estadoPedido = 'ENTREGADO' WHERE idOperacion = ?", idOperacion);
            jdbc.update("UPDATE operacion SET estadoOperacion = 'PAGADA' WHERE idOperacion = ?", idOperacion);
        } else {
            throw new IllegalArgumentException("Transicion de estado invalida: " + actual + " -> " + nuevoEstado);
        }
    }

    public List<Map<String, Object>> listarAuditoria(int idSede) {
        String sql = "SELECT * FROM ("
                + "SELECT o.fechaCreacion AS fechaOrd, DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "s.nombre AS nombreSede, "
                + "COALESCE(CONCAT(pe.nombre, ' ', pe.apellido), o.nombreCliente, 'Sistema') AS usuario, "
                + "CASE WHEN o.tipoOperacion IN ('INGRESO_TIENDA','AJUSTE_ENCARGADO') "
                + "     THEN CONCAT(o.tipoOperacion, ' · ', o.cantidad, ' unid. · ', COALESCE(o.observacion, '')) "
                + "     ELSE CONCAT('Operacion #', o.idOperacion, ' (', o.tipoOperacion, ') · ', o.estadoOperacion, ' · S/ ', o.total) END AS accion "
                + "FROM operacion o "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "LEFT JOIN empleado e ON e.idEmpleado = o.idEmpleado "
                + "LEFT JOIN persona pe ON pe.idPersona = e.idPersona "
                + "WHERE o.idSede = ? "
                + "UNION ALL "
                + "SELECT pg.fecha AS fechaOrd, DATE_FORMAT(pg.fecha, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "s.nombre AS nombreSede, 'Caja / Web' AS usuario, "
                + "CONCAT('Cobro operacion #', pg.idOperacion, ' · ', pg.metodoPago, ' · S/ ', pg.total) AS accion "
                + "FROM pago pg "
                + "INNER JOIN operacion o ON o.idOperacion = pg.idOperacion "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "WHERE o.idSede = ? "
                + ") aud ORDER BY aud.fechaOrd DESC LIMIT 100";
        return jdbc.queryForList(sql, idSede, idSede);
    }

    @Transactional
    public Map<String, Object> registrarPedidoWeb(int idCliente, int idSede, String modalidad, String metodoPago,
            String direccion, String referencia, String telefono, String codigoOp, List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El carrito esta vacio.");
        }
        String tipoOp = "DELIVERY".equals(modalidad) ? "DELIVERY" : "RECOJO";
        String estadoOp = "EFECTIVO".equals(metodoPago) ? "ABIERTA" : "PAGADA";
        BigDecimal envio = "DELIVERY".equals(modalidad) ? new BigDecimal("5.00") : BigDecimal.ZERO;
        BigDecimal subtotalItems = BigDecimal.ZERO;
        for (Map<String, Object> it : items) {
            int cant = ((Number) it.get("cantidad")).intValue();
            BigDecimal precio = new BigDecimal(it.get("precio").toString());
            subtotalItems = subtotalItems.add(precio.multiply(BigDecimal.valueOf(cant)));
        }
        BigDecimal total = subtotalItems.add(envio);

        KeyHolder khOp = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO operacion (idSede, tipoOperacion, estadoOperacion, idCliente, nombreCliente, metodoPago, cuentaSolicitada, total) "
                    + "VALUES (?, ?, ?, ?, 'Cliente Web', ?, 0, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idSede);
            ps.setString(2, tipoOp);
            ps.setString(3, estadoOp);
            ps.setInt(4, idCliente);
            ps.setString(5, metodoPago);
            ps.setBigDecimal(6, total);
            return ps;
        }, khOp);
        int idOperacion = khOp.getKey().intValue();

        KeyHolder khPed = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO pedido (idOperacion, estadoPedido) VALUES (?, 'PENDIENTE')",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idOperacion);
            return ps;
        }, khPed);
        int idPedido = khPed.getKey().intValue();

        for (Map<String, Object> it : items) {
            int idProd = ((Number) it.get("idProducto")).intValue();
            int cant = ((Number) it.get("cantidad")).intValue();
            BigDecimal precio = new BigDecimal(it.get("precio").toString());
            String cremas = it.get("cremas") != null ? it.get("cremas").toString() : "";
            String nota = it.get("bebida") != null && !it.get("bebida").toString().isEmpty()
                    ? "Bebida: " + it.get("bebida").toString() : "";
            jdbc.update("INSERT INTO detalle_pedido (idPedido, idProducto, cantidad, precioUnitario, notaCocina, cremasSeleccionadas) "
                    + "VALUES (?, ?, ?, ?, ?, ?)",
                    idPedido, idProd, cant, precio, nota, cremas);

            List<Map<String, Object>> st = jdbc.queryForList(
                    "SELECT stockActual FROM stock_sede WHERE idSede = ? AND idProducto = ?", idSede, idProd);
            int actual = st.isEmpty() ? 0 : ((Number) st.get(0).get("stockActual")).intValue();
            int nuevoStock = Math.max(0, actual - cant);
            jdbc.update("UPDATE stock_sede SET stockActual = ? WHERE idSede = ? AND idProducto = ?",
                    nuevoStock, idSede, idProd);
        }

        if ("DELIVERY".equals(tipoOp)) {
            jdbc.update("INSERT INTO operacion_delivery (idOperacion, estadoDelivery, direccionDestino, referencia, telefonoContacto, costoEnvio) "
                    + "VALUES (?, 'SIN_ASIGNAR', ?, ?, ?, ?)",
                    idOperacion,
                    direccion != null ? direccion : "Direccion registrada",
                    referencia != null ? referencia : "",
                    telefono != null ? telefono : "999999999",
                    envio);
        }

        if (!"EFECTIVO".equals(metodoPago)) {
            String cod6 = null;
            if (codigoOp != null) {
                String digits = codigoOp.replaceAll("\\D", "");
                if (digits.length() >= 6) cod6 = digits.substring(digits.length() - 6);
            }
            jdbc.update("INSERT INTO pago (idOperacion, metodoPago, total, codigoTransaccion, estado) VALUES (?, ?, ?, ?, 'COBRADO')",
                    idOperacion, metodoPago, total, cod6);
        }

        return Map.of("idOperacion", idOperacion, "idPedido", idPedido, "codigo", "BC-" + String.format("%06d", idOperacion));
    }

    public List<Map<String, Object>> listarPedidosCliente(int idCliente) {
        String sql = "SELECT o.idOperacion AS idPedido, CONCAT('BC-', LPAD(o.idOperacion, 6, '0')) AS codigo, "
                + "DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fecha, s.nombre AS sede, "
                + "CASE WHEN o.tipoOperacion='DELIVERY' THEN 'Delivery' ELSE 'Para llevar' END AS modalidad, "
                + "o.metodoPago AS metodo, o.total, "
                + "COALESCE(od.estadoDelivery, p.estadoPedido, o.estadoOperacion) AS estado "
                + "FROM operacion o "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "LEFT JOIN operacion_delivery od ON od.idOperacion = o.idOperacion "
                + "LEFT JOIN pedido p ON p.idOperacion = o.idOperacion "
                + "WHERE o.idCliente = ? AND o.tipoOperacion IN ('SALON','DELIVERY','RECOJO') "
                + "ORDER BY o.fechaCreacion DESC, o.idOperacion DESC";
        return jdbc.queryForList(sql, idCliente);
    }
}
