package com.brasaschicken.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio unificado del Modulo 4: Caja, Pagos y Comprobantes (Boleta/Factura)
 * integrado sobre la base de datos brasas_chicken.
 */
@Service
public class CajaComprobanteService {

    private final JdbcTemplate jdbc;

    public CajaComprobanteService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> listarCajeros(int idSede) {
        String sql = "SELECT e.idEmpleado, e.idSede, CONCAT(p.nombre, ' ', p.apellido) AS nombreCompleto, e.turno "
                + "FROM empleado e "
                + "INNER JOIN persona p ON p.idPersona = e.idPersona "
                + "INNER JOIN rol r ON r.idRol = p.idRol "
                + "WHERE (r.codigo = 'CAJERO' OR r.nombre = 'Cajero') AND e.idSede = ? AND p.estado = 1 "
                + "ORDER BY p.nombre";
        return jdbc.queryForList(sql, idSede);
    }

    public Map<String, Object> cajaActiva(int idSede) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT sc.idSesionCaja, sc.idSede, s.nombre AS nombreSede, sc.idCajero, "
                + "CONCAT(p.nombre, ' ', p.apellido) AS cajero, sc.fondoInicial, "
                + "DATE_FORMAT(sc.fechaApertura, '%d/%m/%Y %H:%i') AS fechaAperturaFmt "
                + "FROM sesion_caja sc "
                + "INNER JOIN sede s ON s.idSede = sc.idSede "
                + "INNER JOIN empleado e ON e.idEmpleado = sc.idCajero "
                + "INNER JOIN persona p ON p.idPersona = e.idPersona "
                + "WHERE sc.idSede = ? AND sc.abierta = 1 LIMIT 1",
                idSede);
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> caja = new HashMap<>(rows.get(0));
        int idSesion = ((Number) caja.get("idSesionCaja")).intValue();
        BigDecimal fondo = new BigDecimal(caja.get("fondoInicial").toString());
        BigDecimal ef = jdbc.queryForObject(
                "SELECT COALESCE(SUM(total), 0) FROM pago WHERE idSesionCaja = ? AND metodoPago = 'EFECTIVO' AND estado = 'COBRADO'",
                BigDecimal.class, idSesion);
        BigDecimal totalAll = jdbc.queryForObject(
                "SELECT COALESCE(SUM(total), 0) FROM pago WHERE idSesionCaja = ? AND estado = 'COBRADO'",
                BigDecimal.class, idSesion);
        caja.put("cobrosEfectivo", ef);
        caja.put("totalCobrado", totalAll);
        caja.put("efectivoEsperado", fondo.add(ef).setScale(2, RoundingMode.HALF_UP));
        return caja;
    }

    @Transactional
    public void abrirCaja(int idSede, int idCajero, BigDecimal fondoInicial) {
        if (fondoInicial == null || fondoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El fondo inicial no puede ser negativo.");
        }
        Integer abiertas = jdbc.queryForObject(
                "SELECT COUNT(*) FROM sesion_caja WHERE idSede = ? AND abierta = 1", Integer.class, idSede);
        if (abiertas != null && abiertas > 0) {
            throw new IllegalArgumentException("Ya existe una caja abierta en esta sede.");
        }
        List<Map<String, Object>> emp = jdbc.queryForList(
                "SELECT e.idSede, r.codigo, r.nombre AS rol FROM empleado e "
                + "INNER JOIN persona p ON p.idPersona = e.idPersona "
                + "INNER JOIN rol r ON r.idRol = p.idRol WHERE e.idEmpleado = ?",
                idCajero);
        if (emp.isEmpty() || (!"CAJERO".equals(emp.get(0).get("codigo")) && !"Cajero".equals(emp.get(0).get("rol")))) {
            throw new IllegalArgumentException("El empleado seleccionado no tiene rol Cajero.");
        }
        if (((Number) emp.get(0).get("idSede")).intValue() != idSede) {
            throw new IllegalArgumentException("El cajero no pertenece a la sede seleccionada.");
        }
        jdbc.update("INSERT INTO sesion_caja (idSede, idCajero, abierta, fondoInicial) VALUES (?, ?, 1, ?)",
                idSede, idCajero, fondoInicial.setScale(2, RoundingMode.HALF_UP));
    }

    @Transactional
    public void cerrarCaja(int idSesionCaja, BigDecimal efectivoContado) {
        if (efectivoContado == null || efectivoContado.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ingrese el efectivo contado valido.");
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT fondoInicial, abierta FROM sesion_caja WHERE idSesionCaja = ?", idSesionCaja);
        if (rows.isEmpty() || !Boolean.TRUE.equals(rows.get(0).get("abierta")) && ((Number) rows.get(0).get("abierta")).intValue() != 1) {
            throw new IllegalArgumentException("La caja no esta abierta.");
        }
        BigDecimal fondo = new BigDecimal(rows.get(0).get("fondoInicial").toString());
        BigDecimal ef = jdbc.queryForObject(
                "SELECT COALESCE(SUM(total), 0) FROM pago WHERE idSesionCaja = ? AND metodoPago = 'EFECTIVO' AND estado = 'COBRADO'",
                BigDecimal.class, idSesionCaja);
        BigDecimal esperado = fondo.add(ef).setScale(2, RoundingMode.HALF_UP);
        jdbc.update("UPDATE sesion_caja SET abierta = 0, fechaCierre = NOW(), efectivoEsperado = ?, efectivoContado = ? WHERE idSesionCaja = ?",
                esperado, efectivoContado.setScale(2, RoundingMode.HALF_UP), idSesionCaja);
    }

    public List<Map<String, Object>> listarOperacionesPendientes(int idSede) {
        String sql = "SELECT o.idOperacion, CONCAT('BC-', LPAD(o.idOperacion, 6, '0')) AS codigo, "
                + "o.tipoOperacion, COALESCE(o.nombreCliente, 'Cliente') AS cliente, o.metodoPago, o.total, "
                + "DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt "
                + "FROM operacion o "
                + "WHERE o.idSede = ? AND o.estadoOperacion = 'ABIERTA' "
                + "AND o.tipoOperacion IN ('SALON','DELIVERY','RECOJO') "
                + "AND (o.tipoOperacion='DELIVERY' OR o.idEmpleado IS NULL OR o.cuentaSolicitada=1) "
                + "AND NOT EXISTS (SELECT 1 FROM pago p WHERE p.idOperacion = o.idOperacion AND p.estado = 'COBRADO') "
                + "ORDER BY o.fechaCreacion DESC LIMIT 50";
        return jdbc.queryForList(sql, idSede);
    }

    public List<Map<String, Object>> listarDeliveriesPorLiquidar(int idSede) {
        String sql = "SELECT od.idOperacion, CONCAT('BC-', LPAD(od.idOperacion, 6, '0')) AS codigo, "
                + "COALESCE(o.nombreCliente, 'Cliente web') AS cliente, o.total, "
                + "COALESCE(CONCAT(pe.nombre, ' ', pe.apellido), 'Repartidor') AS repartidor, "
                + "DATE_FORMAT(od.horaEntrega, '%d/%m/%Y %H:%i') AS horaEntregaFmt "
                + "FROM operacion_delivery od "
                + "INNER JOIN operacion o ON o.idOperacion = od.idOperacion "
                + "LEFT JOIN empleado e ON e.idEmpleado = od.idEmpleado "
                + "LEFT JOIN persona pe ON pe.idPersona = e.idPersona "
                + "WHERE o.idSede = ? AND od.estadoDelivery = 'ENTREGADO' AND od.liquidadoEnCaja = 0 "
                + "AND o.metodoPago = 'EFECTIVO' "
                + "ORDER BY od.horaEntrega DESC";
        return jdbc.queryForList(sql, idSede);
    }

    @Transactional
    public void liquidarDeliveryEnCaja(int idOperacion, int idSesionCaja) {
        Map<String, Object> caja = jdbc.queryForMap("SELECT abierta FROM sesion_caja WHERE idSesionCaja = ?", idSesionCaja);
        if (((Number) caja.get("abierta")).intValue() != 1) {
            throw new IllegalArgumentException("La caja debe estar abierta para liquidar.");
        }
        jdbc.update("UPDATE pago SET idSesionCaja = ? WHERE idOperacion = ? AND estado = 'COBRADO'", idSesionCaja, idOperacion);
        jdbc.update("UPDATE operacion_delivery SET liquidadoEnCaja = 1 WHERE idOperacion = ?", idOperacion);
    }

    @Transactional
    public void registrarPagoCaja(int idOperacion, int idSesionCaja, String metodo,
            BigDecimal montoRecibido, String codigoTransaccion) {
        List<Map<String, Object>> cajaRows = jdbc.queryForList(
                "SELECT idSede, CAST(abierta AS UNSIGNED) AS abierta FROM sesion_caja WHERE idSesionCaja = ? FOR UPDATE", idSesionCaja);
        if (cajaRows.isEmpty() || ((Number) cajaRows.get(0).get("abierta")).intValue() != 1) {
            throw new IllegalArgumentException("Debe abrir una caja primero.");
        }
        int idSedeCaja = ((Number) cajaRows.get(0).get("idSede")).intValue();

        List<Map<String, Object>> opRows = jdbc.queryForList(
                "SELECT idSede, tipoOperacion, estadoOperacion, total FROM operacion WHERE idOperacion = ? "
                + "AND (tipoOperacion='DELIVERY' OR idEmpleado IS NULL OR cuentaSolicitada=1) FOR UPDATE", idOperacion);
        if (opRows.isEmpty()) {
            throw new IllegalArgumentException("Operación inexistente o pendiente de solicitud de cuenta.");
        }
        Map<String, Object> op = opRows.get(0);
        if (((Number) op.get("idSede")).intValue() != idSedeCaja) {
            throw new IllegalArgumentException("La operacion no pertenece a esta sede.");
        }
        if (!"ABIERTA".equals(op.get("estadoOperacion").toString())) {
            throw new IllegalArgumentException("La operacion ya no esta abierta.");
        }
        BigDecimal total = new BigDecimal(op.get("total").toString());
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total de operacion invalido.");
        }
        Integer pagos = jdbc.queryForObject("SELECT COUNT(*) FROM pago WHERE idOperacion = ? AND estado = 'COBRADO'", Integer.class, idOperacion);
        if (pagos != null && pagos > 0) {
            throw new IllegalArgumentException("La operacion ya fue cobrada.");
        }

        BigDecimal rec = null;
        String cod = null;
        if ("EFECTIVO".equals(metodo)) {
            if (montoRecibido == null || montoRecibido.compareTo(total) < 0) {
                throw new IllegalArgumentException("El monto recibido debe cubrir el total (S/ " + total + ").");
            }
            rec = montoRecibido.setScale(2, RoundingMode.HALF_UP);
        } else {
            if (codigoTransaccion == null || !codigoTransaccion.matches("\\d{6}")) {
                throw new IllegalArgumentException("El codigo de transaccion debe tener exactamente 6 digitos.");
            }
            cod = codigoTransaccion;
        }

        jdbc.update("INSERT INTO pago (idOperacion, idSesionCaja, metodoPago, total, montoRecibido, codigoTransaccion, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'COBRADO')",
                idOperacion, idSesionCaja, metodo, total, rec, cod);
        jdbc.update("UPDATE operacion SET estadoOperacion = 'PAGADA', metodoPago = ? WHERE idOperacion = ?",
                metodo, idOperacion);
        if ("DELIVERY".equals(op.get("tipoOperacion").toString())) {
            jdbc.update("UPDATE operacion_delivery SET liquidadoEnCaja = 1 WHERE idOperacion = ?", idOperacion);
        }
    }

    public List<Map<String, Object>> listarPagos(int idSede) {
        String sql = "SELECT pg.idPago, pg.idOperacion, CONCAT('BC-', LPAD(pg.idOperacion, 6, '0')) AS codigoOp, "
                + "DATE_FORMAT(pg.fecha, '%d/%m/%Y %H:%i') AS fechaFmt, pg.metodoPago, pg.total, "
                + "pg.montoRecibido, pg.codigoTransaccion, pg.estado, "
                + "CONCAT(cp.serie, '-', LPAD(cp.numero, 6, '0')) AS comprobante "
                + "FROM pago pg "
                + "INNER JOIN operacion o ON o.idOperacion = pg.idOperacion "
                + "LEFT JOIN comprobante_pago cp ON cp.idPago = pg.idPago "
                + "WHERE o.idSede = ? "
                + "ORDER BY pg.fecha DESC, pg.idPago DESC LIMIT 50";
        return jdbc.queryForList(sql, idSede);
    }

    public List<Map<String, Object>> listarPagosSinComprobante(int idSede) {
        String sql = "SELECT pg.idPago, pg.idOperacion, CONCAT('BC-', LPAD(pg.idOperacion, 6, '0')) AS codigoOp, "
                + "DATE_FORMAT(pg.fecha, '%d/%m/%Y %H:%i') AS fechaFmt, pg.metodoPago, pg.total, "
                + "COALESCE(o.nombreCliente, 'Cliente') AS cliente "
                + "FROM pago pg "
                + "INNER JOIN operacion o ON o.idOperacion = pg.idOperacion "
                + "WHERE o.idSede = ? AND pg.estado = 'COBRADO' "
                + "AND NOT EXISTS (SELECT 1 FROM comprobante_pago cp WHERE cp.idPago = pg.idPago) "
                + "ORDER BY pg.fecha DESC LIMIT 50";
        return jdbc.queryForList(sql, idSede);
    }

    public List<Map<String, Object>> listarComprobantes(int idSede) {
        String sql = "SELECT cp.idComprobante, cp.idPago, cp.tipoComprobante, "
                + "CONCAT(cp.serie, '-', LPAD(cp.numero, 6, '0')) AS numeroCompleto, "
                + "COALESCE(cp.docCliente, '-') AS docCliente, "
                + "DATE_FORMAT(cp.fechaEmision, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "cp.subtotal, cp.igv, cp.total, cp.estado "
                + "FROM comprobante_pago cp "
                + "INNER JOIN pago pg ON pg.idPago = cp.idPago "
                + "INNER JOIN operacion o ON o.idOperacion = pg.idOperacion "
                + "WHERE o.idSede = ? "
                + "ORDER BY cp.fechaEmision DESC, cp.idComprobante DESC LIMIT 50";
        return jdbc.queryForList(sql, idSede);
    }

    @Transactional
    public Map<String, Object> emitirComprobante(int idPago, String tipo, String docCliente) {
        if (!"BOLETA".equals(tipo) && !"FACTURA".equals(tipo)) {
            throw new IllegalArgumentException("Tipo de comprobante invalido (BOLETA o FACTURA).");
        }
        String doc = docCliente != null ? docCliente.trim() : "";
        if ("FACTURA".equals(tipo) && !doc.matches("\\d{11}")) {
            throw new IllegalArgumentException("La factura requiere RUC de 11 digitos.");
        }
        if ("BOLETA".equals(tipo) && !doc.isEmpty() && !doc.matches("\\d{8}")) {
            throw new IllegalArgumentException("La boleta requiere DNI de 8 digitos o vacio.");
        }
        List<Map<String, Object>> pagoRows = jdbc.queryForList(
                "SELECT total, estado FROM pago WHERE idPago = ?", idPago);
        if (pagoRows.isEmpty() || !"COBRADO".equals(pagoRows.get(0).get("estado").toString())) {
            throw new IllegalArgumentException("El pago no esta disponible.");
        }
        Integer existe = jdbc.queryForObject(
                "SELECT COUNT(*) FROM comprobante_pago WHERE idPago = ?", Integer.class, idPago);
        if (existe != null && existe > 0) {
            throw new IllegalArgumentException("El pago ya tiene comprobante emitido.");
        }

        Map<String, Object> serieRow = jdbc.queryForMap(
                "SELECT idSerie, serie, ultimoNumero FROM serie_comprobante WHERE tipoComprobante = ? FOR UPDATE", tipo);
        int idSerie = ((Number) serieRow.get("idSerie")).intValue();
        String serie = serieRow.get("serie").toString();
        int numero = ((Number) serieRow.get("ultimoNumero")).intValue() + 1;

        BigDecimal total = new BigDecimal(pagoRows.get(0).get("total").toString()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = total.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(subtotal).setScale(2, RoundingMode.HALF_UP);

        jdbc.update("UPDATE serie_comprobante SET ultimoNumero = ? WHERE idSerie = ?", numero, idSerie);
        jdbc.update("INSERT INTO comprobante_pago (idPago, tipoComprobante, serie, numero, docCliente, subtotal, igv, total, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'EMITIDO')",
                idPago, tipo, serie, numero, doc.isEmpty() ? null : doc, subtotal, igv, total);

        return Map.of("ok", "Comprobante " + serie + "-" + String.format("%06d", numero) + " emitido correctamente.");
    }

    @Transactional
    public void anularComprobante(int idComprobante) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT estado FROM comprobante_pago WHERE idComprobante = ?", idComprobante);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Comprobante no encontrado.");
        }
        if ("ANULADO".equals(rows.get(0).get("estado").toString())) {
            throw new IllegalArgumentException("El comprobante ya esta anulado.");
        }
        jdbc.update("UPDATE comprobante_pago SET estado = 'ANULADO' WHERE idComprobante = ?", idComprobante);
    }
}
