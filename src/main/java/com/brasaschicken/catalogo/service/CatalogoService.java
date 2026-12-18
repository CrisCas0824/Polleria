package com.brasaschicken.catalogo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio del Modulo 2: Catalogo, Inventario (consulta) y Promociones.
 *
 * @author smt2d
 */
@Service
public class CatalogoService {

    private final JdbcTemplate jdbc;

    public CatalogoService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> listarSedes() {
        return jdbc.queryForList(
                "SELECT idSede, nombre, ubicacion, telefono, horario FROM sede WHERE estado = 1 ORDER BY idSede");
    }

    // ===== CATEGORIAS =====
    public List<Map<String, Object>> listarCategorias(boolean soloActivas) {
        String sql = "SELECT c.idCategoria, c.nombre, c.estado, COUNT(p.idProducto) AS cantidadProductos "
                + "FROM categoria c "
                + "LEFT JOIN producto p ON p.idCategoria = c.idCategoria "
                + (soloActivas ? "WHERE c.estado = 1 " : "")
                + "GROUP BY c.idCategoria, c.nombre, c.estado "
                + "ORDER BY c.idCategoria";
        return jdbc.queryForList(sql);
    }

    private String validarNombreCategoria(String nombre, Integer excluirId) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoria es obligatorio.");
        }
        String limpio = nombre.trim();
        Integer count = excluirId == null
                ? jdbc.queryForObject("SELECT COUNT(*) FROM categoria WHERE LOWER(nombre) = LOWER(?)", Integer.class, limpio)
                : jdbc.queryForObject("SELECT COUNT(*) FROM categoria WHERE LOWER(nombre) = LOWER(?) AND idCategoria <> ?",
                        Integer.class, limpio, excluirId);
        if (count != null && count > 0) {
            throw new IllegalArgumentException("Ya existe una categoria con el nombre \"" + limpio + "\".");
        }
        return limpio;
    }

    public void crearCategoria(String nombre) {
        String limpio = validarNombreCategoria(nombre, null);
        jdbc.update("INSERT INTO categoria (nombre, estado) VALUES (?, 1)", limpio);
    }

    public void actualizarCategoria(int idCategoria, String nombre, Boolean estado) {
        String limpio = validarNombreCategoria(nombre, idCategoria);
        if (estado != null) {
            jdbc.update("UPDATE categoria SET nombre = ?, estado = ? WHERE idCategoria = ?",
                    limpio, estado ? 1 : 0, idCategoria);
        } else {
            jdbc.update("UPDATE categoria SET nombre = ? WHERE idCategoria = ?", limpio, idCategoria);
        }
    }

    public void cambiarEstadoCategoria(int idCategoria, boolean estado) {
        jdbc.update("UPDATE categoria SET estado = ? WHERE idCategoria = ?", estado ? 1 : 0, idCategoria);
    }

    // ===== PRODUCTOS =====
    public List<Map<String, Object>> listarCatalogoCliente(int idSede, Integer idCategoria, String buscar) {
        boolean porSede = idSede > 0;
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.idProducto, p.idCategoria, c.nombre AS nombreCategoria, ");
        sql.append("p.nombre, p.descripcion, p.precio, p.imagen, p.stockMinimo, ");
        if (porSede) {
            sql.append("COALESCE(ss.stockActual, 0) AS stockActual, COALESCE(ss.disponible, 0) AS disponible, ");
        } else {
            sql.append("COALESCE((SELECT MAX(s2.stockActual) FROM stock_sede s2 WHERE s2.idProducto = p.idProducto AND s2.disponible = 1), 0) AS stockActual, ");
            sql.append("1 AS disponible, ");
        }
        sql.append("(SELECT pr.nombre FROM promocion pr ");
        sql.append(" WHERE pr.idProducto = p.idProducto AND pr.activa = 1 ");
        sql.append(" AND CURDATE() BETWEEN pr.fechaInicio AND pr.fechaFin ");
        sql.append(" ORDER BY pr.descuentoPorcentaje DESC LIMIT 1) AS nombrePromocion, ");
        sql.append("(SELECT pr.descuentoPorcentaje FROM promocion pr ");
        sql.append(" WHERE pr.idProducto = p.idProducto AND pr.activa = 1 ");
        sql.append(" AND CURDATE() BETWEEN pr.fechaInicio AND pr.fechaFin ");
        sql.append(" ORDER BY pr.descuentoPorcentaje DESC LIMIT 1) AS descuentoPorcentaje ");
        sql.append("FROM producto p ");
        sql.append("INNER JOIN categoria c ON c.idCategoria = p.idCategoria ");
        List<Object> params = new ArrayList<>();
        if (porSede) {
            sql.append("INNER JOIN stock_sede ss ON ss.idProducto = p.idProducto AND ss.idSede = ? ");
            sql.append("WHERE p.estado = 1 AND c.estado = 1 AND ss.disponible = 1 ");
            params.add(idSede);
        } else {
            sql.append("WHERE p.estado = 1 AND c.estado = 1 ");
        }
        if (idCategoria != null && idCategoria > 0) {
            sql.append("AND p.idCategoria = ? ");
            params.add(idCategoria);
        }
        if (buscar != null && !buscar.trim().isEmpty()) {
            sql.append("AND (p.nombre LIKE ? OR p.descripcion LIKE ?) ");
            String q = "%" + buscar.trim() + "%";
            params.add(q);
            params.add(q);
        }
        sql.append("ORDER BY p.idProducto");

        List<Map<String, Object>> rows = jdbc.queryForList(sql.toString(), params.toArray());
        for (Map<String, Object> r : rows) {
            BigDecimal precio = (BigDecimal) r.get("precio");
            BigDecimal desc = (BigDecimal) r.get("descuentoPorcentaje");
            if (desc != null && desc.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal factor = BigDecimal.ONE.subtract(desc.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
                r.put("precioFinal", precio.multiply(factor).setScale(2, RoundingMode.HALF_UP));
            } else {
                r.put("precioFinal", precio);
            }
            int stockActual = ((Number) r.get("stockActual")).intValue();
            r.put("agotado", stockActual <= 0);
        }
        return rows;
    }

    public List<Map<String, Object>> listarProductosAdmin() {
        String sql = "SELECT p.idProducto, p.idCategoria, c.nombre AS nombreCategoria, "
                + "p.nombre, p.descripcion, p.precio, p.imagen, p.stockMinimo, p.estado "
                + "FROM producto p INNER JOIN categoria c ON c.idCategoria = p.idCategoria "
                + "ORDER BY p.idProducto";
        return jdbc.queryForList(sql);
    }

    private String validarProducto(String nombre, BigDecimal precio, int stockMinimo, Integer excluirId) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        String limpio = nombre.trim();
        Integer count = excluirId == null
                ? jdbc.queryForObject("SELECT COUNT(*) FROM producto WHERE LOWER(nombre) = LOWER(?)", Integer.class, limpio)
                : jdbc.queryForObject("SELECT COUNT(*) FROM producto WHERE LOWER(nombre) = LOWER(?) AND idProducto <> ?",
                        Integer.class, limpio, excluirId);
        if (count != null && count > 0) {
            throw new IllegalArgumentException("Ya existe un producto con el nombre \"" + limpio + "\".");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que 0.");
        }
        if (stockMinimo < 0) {
            throw new IllegalArgumentException("El stock minimo no puede ser negativo.");
        }
        return limpio;
    }

    @Transactional
    public void crearProducto(int idCategoria, String nombre, String descripcion,
            BigDecimal precio, String imagen, int stockMinimo) {
        String limpio = validarProducto(nombre, precio, stockMinimo, null);
        String img = (imagen == null || imagen.trim().isEmpty()) ? "images/chicken.jpg" : imagen.trim();
        String desc = descripcion == null ? "" : descripcion.trim();

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO producto (idCategoria, nombre, descripcion, precio, imagen, stockMinimo, estado) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 1)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idCategoria);
            ps.setString(2, limpio);
            ps.setString(3, desc);
            ps.setBigDecimal(4, precio);
            ps.setString(5, img);
            ps.setInt(6, stockMinimo);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            int idProducto = key.intValue();
            List<Integer> sedes = jdbc.queryForList("SELECT idSede FROM sede WHERE estado = 1", Integer.class);
            for (Integer idSede : sedes) {
                jdbc.update("INSERT IGNORE INTO stock_sede (idSede, idProducto, stockActual, disponible) VALUES (?, ?, 0, 1)",
                        idSede, idProducto);
            }
        }
    }

    public void actualizarProducto(int idProducto, int idCategoria, String nombre, String descripcion,
            BigDecimal precio, String imagen, Integer stockMinimo, Boolean estado) {
        int min = stockMinimo != null ? stockMinimo : 5;
        String limpio = validarProducto(nombre, precio, min, idProducto);
        String desc = descripcion == null ? "" : descripcion.trim();
        String img = (imagen == null || imagen.trim().isEmpty()) ? "images/chicken.jpg" : imagen.trim();

        if (estado != null) {
            jdbc.update("UPDATE producto SET idCategoria = ?, nombre = ?, descripcion = ?, precio = ?, "
                    + "imagen = ?, stockMinimo = ?, estado = ? WHERE idProducto = ?",
                    idCategoria, limpio, desc, precio, img, min, estado ? 1 : 0, idProducto);
        } else {
            jdbc.update("UPDATE producto SET idCategoria = ?, nombre = ?, descripcion = ?, precio = ?, "
                    + "imagen = ?, stockMinimo = ? WHERE idProducto = ?",
                    idCategoria, limpio, desc, precio, img, min, idProducto);
        }
    }

    public void cambiarEstadoProducto(int idProducto, boolean estado) {
        jdbc.update("UPDATE producto SET estado = ? WHERE idProducto = ?", estado ? 1 : 0, idProducto);
    }

    // ===== PROMOCIONES =====
    public List<Map<String, Object>> listarPromociones(Integer idSede) {
        if (idSede != null && idSede > 0) {
            String sql = "SELECT pr.idPromocion, pr.idProducto, p.nombre AS nombreProducto, p.precio AS precioOficial, "
                    + "COALESCE(NULLIF(pr.imagen, ''), p.imagen) AS imagen, pr.imagen AS imagenPromo, p.descripcion, "
                    + "pr.nombre, pr.descuentoPorcentaje, pr.fechaInicio, pr.fechaFin, pr.activa, "
                    + "COALESCE(ss.stockActual, 0) AS stockActual, COALESCE(ss.disponible, 0) AS disponible, "
                    + "(pr.activa = 1 AND CURDATE() BETWEEN pr.fechaInicio AND pr.fechaFin) AS vigente "
                    + "FROM promocion pr "
                    + "INNER JOIN producto p ON p.idProducto = pr.idProducto "
                    + "INNER JOIN stock_sede ss ON ss.idProducto = p.idProducto AND ss.idSede = ? "
                    + "WHERE p.estado = 1 AND ss.disponible = 1 "
                    + "ORDER BY pr.idPromocion DESC";
            return jdbc.queryForList(sql, idSede);
        }
        String sql = "SELECT pr.idPromocion, pr.idProducto, p.nombre AS nombreProducto, p.precio AS precioOficial, "
                + "COALESCE(NULLIF(pr.imagen, ''), p.imagen) AS imagen, pr.imagen AS imagenPromo, p.descripcion, "
                + "pr.nombre, pr.descuentoPorcentaje, pr.fechaInicio, pr.fechaFin, pr.activa, "
                + "(pr.activa = 1 AND CURDATE() BETWEEN pr.fechaInicio AND pr.fechaFin) AS vigente "
                + "FROM promocion pr INNER JOIN producto p ON p.idProducto = pr.idProducto "
                + "ORDER BY pr.idPromocion DESC";
        return jdbc.queryForList(sql);
    }

    private void validarPromocion(String nombre, BigDecimal descuento, String fechaInicio, String fechaFin) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la campana o combo es obligatorio.");
        }
        if (descuento == null || descuento.compareTo(BigDecimal.ZERO) <= 0
                || descuento.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("El descuento debe ser mayor a 0% y hasta 100%.");
        }
        Date fi = Date.valueOf(fechaInicio);
        Date ff = Date.valueOf(fechaFin);
        if (fi.after(ff)) {
            throw new IllegalArgumentException("La fecha Desde no puede ser posterior a la fecha Hasta.");
        }
    }

    public void crearPromocion(int idProducto, String nombre, BigDecimal descuento,
            String fechaInicio, String fechaFin, String imagen) {
        validarPromocion(nombre, descuento, fechaInicio, fechaFin);
        String img = (imagen == null || imagen.trim().isEmpty()) ? null : imagen.trim();
        jdbc.update("INSERT INTO promocion (idProducto, nombre, descuentoPorcentaje, fechaInicio, fechaFin, activa, imagen) "
                + "VALUES (?, ?, ?, ?, ?, 1, ?)",
                idProducto, nombre.trim(), descuento, Date.valueOf(fechaInicio), Date.valueOf(fechaFin), img);
    }

    public void actualizarPromocion(int idPromocion, int idProducto, String nombre, BigDecimal descuento,
            String fechaInicio, String fechaFin, Boolean activa, String imagen) {
        validarPromocion(nombre, descuento, fechaInicio, fechaFin);
        String img = (imagen == null || imagen.trim().isEmpty()) ? null : imagen.trim();
        if (activa != null) {
            jdbc.update("UPDATE promocion SET idProducto = ?, nombre = ?, descuentoPorcentaje = ?, "
                    + "fechaInicio = ?, fechaFin = ?, activa = ?, imagen = ? WHERE idPromocion = ?",
                    idProducto, nombre.trim(), descuento, Date.valueOf(fechaInicio), Date.valueOf(fechaFin),
                    activa ? 1 : 0, img, idPromocion);
        } else {
            jdbc.update("UPDATE promocion SET idProducto = ?, nombre = ?, descuentoPorcentaje = ?, "
                    + "fechaInicio = ?, fechaFin = ?, imagen = ? WHERE idPromocion = ?",
                    idProducto, nombre.trim(), descuento, Date.valueOf(fechaInicio), Date.valueOf(fechaFin),
                    img, idPromocion);
        }
    }

    public void cambiarEstadoPromocion(int idPromocion, boolean activa) {
        jdbc.update("UPDATE promocion SET activa = ? WHERE idPromocion = ?", activa ? 1 : 0, idPromocion);
    }

    // ===== INVENTARIO POR SEDE (SOLO CONSULTA) =====
    public List<Map<String, Object>> listarStockPorSede(int idSede) {
        String sql = "SELECT s.idSede, s.nombre AS nombreSede, p.idProducto, "
                + "CONCAT('P', LPAD(p.idProducto, 3, '0')) AS codigo, "
                + "p.nombre AS nombreProducto, p.descripcion, p.imagen, p.idCategoria, c.nombre AS nombreCategoria, p.precio, "
                + "COALESCE(ss.stockActual, 0) AS stockActual, p.stockMinimo, "
                + "COALESCE(ss.disponible, 0) AS disponible, "
                + "(SELECT COUNT(*) FROM detalle_pedido dp WHERE dp.idProducto = p.idProducto) AS totalVendidos, "
                + "(COALESCE(ss.stockActual, 0) = 0) AS agotado, "
                + "(COALESCE(ss.stockActual, 0) > 0 AND COALESCE(ss.stockActual, 0) <= p.stockMinimo) AS bajoStock, "
                + "CASE WHEN COALESCE(ss.stockActual, 0) = 0 THEN 'Agotado' "
                + "     WHEN COALESCE(ss.stockActual, 0) <= p.stockMinimo THEN 'Stock bajo' "
                + "     ELSE 'Stock disponible' END AS estadoStock "
                + "FROM producto p "
                + "INNER JOIN categoria c ON c.idCategoria = p.idCategoria "
                + "INNER JOIN sede s ON s.idSede = ? "
                + "LEFT JOIN stock_sede ss ON ss.idSede = s.idSede AND ss.idProducto = p.idProducto "
                + "WHERE p.estado = 1 "
                + "ORDER BY p.idProducto";
        return jdbc.queryForList(sql, idSede);
    }

    // ===== DIRECCIONES DEL CLIENTE =====
    public List<Map<String, Object>> listarDireccionesCliente(int idCliente) {
        String sql = "SELECT d.idDireccion, d.alias, d.direccion, d.referencia, d.esPredeterminado, p.telefono "
                + "FROM direccion d "
                + "INNER JOIN cliente c ON c.idCliente = d.idCliente "
                + "INNER JOIN persona p ON p.idPersona = c.idPersona "
                + "WHERE d.idCliente = ? AND d.estado = 1 "
                + "ORDER BY d.esPredeterminado DESC, d.idDireccion";
        return jdbc.queryForList(sql, idCliente);
    }

    public void crearDireccionCliente(int idCliente, String alias, String direccion, String referencia) {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La direccion es obligatoria.");
        }
        String al = (alias == null || alias.trim().isEmpty()) ? "Otra direccion" : alias.trim();
        String ref = (referencia == null) ? "" : referencia.trim();
        jdbc.update("INSERT INTO direccion (idCliente, alias, direccion, referencia, esPredeterminado, estado) "
                + "VALUES (?, ?, ?, ?, 0, 1)",
                idCliente, al, direccion.trim(), ref);
    }

    @Transactional
    public void actualizarStockSede(int idSede, int idProducto, int stockActual, boolean disponible) {
        if (stockActual < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        List<Map<String, Object>> prev = jdbc.queryForList(
                "SELECT stockActual FROM stock_sede WHERE idSede = ? AND idProducto = ?",
                idSede, idProducto);
        int anterior = prev.isEmpty() ? 0 : ((Number) prev.get(0).get("stockActual")).intValue();
        if (!prev.isEmpty()) {
            jdbc.update("UPDATE stock_sede SET stockActual = ?, disponible = ? WHERE idSede = ? AND idProducto = ?",
                    stockActual, disponible ? 1 : 0, idSede, idProducto);
        } else {
            jdbc.update("INSERT INTO stock_sede (idSede, idProducto, stockActual, disponible) VALUES (?, ?, ?, ?)",
                    idSede, idProducto, stockActual, disponible ? 1 : 0);
        }
        int delta = stockActual - anterior;
        if (delta != 0) {
            String tipo = delta > 0 ? "INGRESO_TIENDA" : "AJUSTE_ENCARGADO";
            String obs = delta > 0 ? "Ingreso / reposicion desde inventario" : "Ajuste / merma desde inventario";
            jdbc.update("INSERT INTO operacion (idSede, idEmpleado, tipoOperacion, estadoOperacion, idProducto, cantidad, observacion, cuentaSolicitada, total) "
                    + "VALUES (?, 3, ?, 'REGISTRADA', ?, ?, ?, 0, 0)",
                    idSede, tipo, idProducto, delta, obs);
        }
    }

    public void cambiarDisponibleSede(int idSede, int idProducto, boolean disponible) {
        jdbc.update("UPDATE stock_sede SET disponible = ? WHERE idSede = ? AND idProducto = ?",
                disponible ? 1 : 0, idSede, idProducto);
    }

    @Transactional
    public void eliminarProductoSiSinVentas(int idProducto) {
        Integer vendidos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM detalle_pedido WHERE idProducto = ?",
                Integer.class, idProducto);
        if (vendidos != null && vendidos > 0) {
            throw new IllegalArgumentException("No se puede eliminar: el producto ya registra ventas.");
        }
        jdbc.update("DELETE FROM operacion WHERE idProducto = ?", idProducto);
        jdbc.update("DELETE FROM stock_sede WHERE idProducto = ?", idProducto);
        jdbc.update("DELETE FROM promocion WHERE idProducto = ?", idProducto);
        jdbc.update("DELETE FROM producto WHERE idProducto = ?", idProducto);
    }

    // ===== KARDEX EN OPERACION (BD UNIFICADA) =====
    public List<Map<String, Object>> listarKardex(int idSede, Integer idProducto) {
        String filtroProd1 = (idProducto != null && idProducto > 0) ? "AND o.idProducto = ? " : "";
        String filtroProd2 = (idProducto != null && idProducto > 0) ? "AND dp.idProducto = ? " : "";
        String sql = "SELECT * FROM ("
                + "SELECT o.idOperacion AS idMovimiento, o.idSede, s.nombre AS nombreSede, o.idProducto, "
                + "p.nombre AS nombreProducto, o.tipoOperacion AS tipoMovimiento, o.cantidad, "
                + "COALESCE(ss.stockActual, 0) AS stockResultante, o.observacion, "
                + "o.fechaCreacion AS fechaOrd, DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "COALESCE(CONCAT(pe.nombre, ' ', pe.apellido), 'Gerente') AS empleado "
                + "FROM operacion o "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "INNER JOIN producto p ON p.idProducto = o.idProducto "
                + "LEFT JOIN stock_sede ss ON ss.idSede = o.idSede AND ss.idProducto = o.idProducto "
                + "LEFT JOIN empleado e ON e.idEmpleado = o.idEmpleado "
                + "LEFT JOIN persona pe ON pe.idPersona = e.idPersona "
                + "WHERE o.idSede = ? AND o.tipoOperacion IN ('INGRESO_TIENDA', 'AJUSTE_ENCARGADO') " + filtroProd1
                + "UNION ALL "
                + "SELECT o.idOperacion AS idMovimiento, o.idSede, s.nombre AS nombreSede, dp.idProducto, "
                + "p.nombre AS nombreProducto, 'VENTA' AS tipoMovimiento, -dp.cantidad AS cantidad, "
                + "COALESCE(ss.stockActual, 0) AS stockResultante, CONCAT('Venta operacion #', o.idOperacion) AS observacion, "
                + "o.fechaCreacion AS fechaOrd, DATE_FORMAT(o.fechaCreacion, '%d/%m/%Y %H:%i') AS fechaFmt, "
                + "COALESCE(o.nombreCliente, 'Cliente web') AS empleado "
                + "FROM detalle_pedido dp "
                + "INNER JOIN pedido pd ON pd.idPedido = dp.idPedido "
                + "INNER JOIN operacion o ON o.idOperacion = pd.idOperacion "
                + "INNER JOIN sede s ON s.idSede = o.idSede "
                + "INNER JOIN producto p ON p.idProducto = dp.idProducto "
                + "LEFT JOIN stock_sede ss ON ss.idSede = o.idSede AND ss.idProducto = dp.idProducto "
                + "WHERE o.idSede = ? AND o.estadoOperacion <> 'ANULADA' " + filtroProd2
                + ") k ORDER BY k.fechaOrd DESC, k.idMovimiento DESC LIMIT 100";

        List<Object> params = new ArrayList<>();
        params.add(idSede);
        if (idProducto != null && idProducto > 0) params.add(idProducto);
        params.add(idSede);
        if (idProducto != null && idProducto > 0) params.add(idProducto);
        return jdbc.queryForList(sql, params.toArray());
    }

    @Transactional
    public void registrarMovimientoKardex(int idSede, int idProducto, String tipo, int cantidad, String observacion) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        if (observacion == null || observacion.trim().length() < 4) {
            throw new IllegalArgumentException("La observacion debe tener al menos 4 caracteres.");
        }
        int delta = "INGRESO_TIENDA".equals(tipo) ? cantidad : -cantidad;
        List<Map<String, Object>> prev = jdbc.queryForList(
                "SELECT stockActual FROM stock_sede WHERE idSede = ? AND idProducto = ?",
                idSede, idProducto);
        int anterior = prev.isEmpty() ? 0 : ((Number) prev.get(0).get("stockActual")).intValue();
        int resultante = anterior + delta;
        if (resultante < 0) {
            throw new IllegalArgumentException("Stock insuficiente: actual " + anterior + ", movimiento " + delta);
        }
        if (prev.isEmpty()) {
            jdbc.update("INSERT INTO stock_sede (idSede, idProducto, stockActual, disponible) VALUES (?, ?, ?, 1)",
                    idSede, idProducto, resultante);
        } else {
            jdbc.update("UPDATE stock_sede SET stockActual = ? WHERE idSede = ? AND idProducto = ?",
                    resultante, idSede, idProducto);
        }
        jdbc.update("INSERT INTO operacion (idSede, idEmpleado, tipoOperacion, estadoOperacion, idProducto, cantidad, observacion, cuentaSolicitada, total) "
                + "VALUES (?, 3, ?, 'REGISTRADA', ?, ?, ?, 0, 0)",
                idSede, tipo, idProducto, delta, observacion.trim());
    }

    // ===== DESPACHOS DELIVERY (OPERACION_DELIVERY) =====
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

    // ===== AUDITORIA DESDE OPERACION + PAGO (BD UNIFICADA) =====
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

    // ===== PEDIDOS REALES (OPERACION + PEDIDO + OPERACION_DELIVERY + PAGO) =====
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
