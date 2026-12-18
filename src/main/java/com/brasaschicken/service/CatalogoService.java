package com.brasaschicken.service;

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
}
