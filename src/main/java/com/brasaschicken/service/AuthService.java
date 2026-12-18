package com.brasaschicken.service;

import com.brasaschicken.core.PasswordUtil;
import com.brasaschicken.model.Persona;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de Autenticacion y Personas (Modulo 1 integrado en capa Service de MVC).
 * Consulta la tabla persona + rol + empleado + cliente en MySQL.
 */
@Service
public class AuthService {

    private final JdbcTemplate jdbc;

    public AuthService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Persona autenticarDesdeBD(String correo, String clave) {
        if (correo == null || clave == null || correo.trim().isEmpty() || clave.isEmpty()) {
            return null;
        }
        String sql = "SELECT p.idPersona, p.nombre, p.apellido, p.telefono, p.correo, p.contrasena, p.estado, "
                + "r.codigo AS rolCodigo, r.nombre AS rolNombre, "
                + "e.idEmpleado, e.idSede, c.idCliente "
                + "FROM persona p "
                + "INNER JOIN rol r ON r.idRol = p.idRol "
                + "LEFT JOIN empleado e ON e.idPersona = p.idPersona "
                + "LEFT JOIN cliente c ON c.idPersona = p.idPersona "
                + "WHERE LOWER(p.correo) = LOWER(?) LIMIT 1";
        List<Map<String, Object>> rows = jdbc.queryForList(sql, correo.trim());
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> r = rows.get(0);
        String claveBd = r.get("contrasena") != null ? r.get("contrasena").toString() : "";
        if (!PasswordUtil.matches(clave, claveBd)) {
            return null;
        }
        Object estObj = r.get("estado");
        boolean activo = estObj != null && (Boolean.TRUE.equals(estObj) || (estObj instanceof Number && ((Number) estObj).intValue() == 1));
        if (!activo) {
            throw new IllegalStateException("Tu usuario esta bloqueado (inactivo). Contacta al Administrador.");
        }
        Persona per = new Persona();
        per.setIdPersona(((Number) r.get("idPersona")).intValue());
        per.setNombre(r.get("nombre") != null ? r.get("nombre").toString() : "");
        per.setApellido(r.get("apellido") != null ? r.get("apellido").toString() : "");
        per.setTelefono(r.get("telefono") != null ? r.get("telefono").toString() : "");
        per.setCorreo(r.get("correo") != null ? r.get("correo").toString() : "");
        per.setRolCodigo(r.get("rolCodigo") != null ? r.get("rolCodigo").toString() : "CLIENTE");
        per.setRolNombre(r.get("rolNombre") != null ? r.get("rolNombre").toString() : "Cliente");
        if (r.get("idSede") != null) per.setIdSede(((Number) r.get("idSede")).intValue());
        if (r.get("idEmpleado") != null) per.setIdEmpleado(((Number) r.get("idEmpleado")).intValue());
        if (r.get("idCliente") != null) per.setIdCliente(((Number) r.get("idCliente")).intValue());
        return per;
    }

    public String resolverDestinoPorRol(String rolCodigo) {
        if (rolCodigo == null) return "index.html";
        return switch (rolCodigo.toUpperCase()) {
            case "ADMIN", "ADMINISTRADOR", "SUPERADMIN" -> "admin.html";
            case "GERENTE", "CAJERO" -> "inventario.html";
            case "MESERO", "COCINA" -> "salon.html";
            case "REPARTIDOR" -> "repartidor.html";
            default -> "index.html";
        };
    }

    public String normalizarRol(String rolCodigo) {
        if (rolCodigo == null) return "CLIENTE";
        return switch (rolCodigo.toUpperCase()) {
            case "ADMIN", "ADMINISTRADOR", "SUPERADMIN", "DUENO" -> "ADMINISTRADOR";
            case "GERENTE" -> "GERENTE";
            case "CAJERO" -> "CAJERO";
            case "MESERO" -> "MESERO";
            case "COCINA" -> "COCINA";
            case "REPARTIDOR" -> "REPARTIDOR";
            default -> "CLIENTE";
        };
    }

    @Transactional
    public Persona registrarCliente(String dni, String telefono, String nombres, String apellidos, String correo, String clave) {
        String dniLimpio = dni != null ? dni.trim() : "";
        String telLimpio = telefono != null ? telefono.trim() : "";
        String nomLimpio = nombres != null ? nombres.trim() : "";
        String apeLimpio = apellidos != null ? apellidos.trim() : "";
        String correoLimpio = correo != null ? correo.trim().toLowerCase() : "";

        if (!dniLimpio.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 digitos.");
        }
        if (!telLimpio.matches("\\d{9}")) {
            throw new IllegalArgumentException("El telefono debe tener 9 digitos.");
        }
        if (nomLimpio.length() < 2 || apeLimpio.length() < 2) {
            throw new IllegalArgumentException("Ingresa tus nombres y apellidos completos.");
        }
        if (!correoLimpio.contains("@") || correoLimpio.length() < 5) {
            throw new IllegalArgumentException("Ingresa un correo electronico valido.");
        }
        if (clave == null || clave.length() < 6) {
            throw new IllegalArgumentException("La contrasena debe tener al menos 6 caracteres.");
        }

        Integer existeCorreo = jdbc.queryForObject("SELECT COUNT(*) FROM persona WHERE LOWER(correo) = ?", Integer.class, correoLimpio);
        if (existeCorreo != null && existeCorreo > 0) {
            throw new IllegalArgumentException("Ya existe una cuenta registrada con ese correo.");
        }
        Integer existeDni = jdbc.queryForObject("SELECT COUNT(*) FROM cliente WHERE dni = ?", Integer.class, dniLimpio);
        if (existeDni != null && existeDni > 0) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con ese DNI.");
        }

        Integer idRolCliente = jdbc.queryForObject(
                "SELECT idRol FROM rol WHERE codigo = 'CLIENTE' OR nombre = 'Cliente' LIMIT 1", Integer.class);

        KeyHolder khPer = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO persona (idRol, nombre, apellido, telefono, correo, contrasena, estado) VALUES (?, ?, ?, ?, ?, ?, 1)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idRolCliente);
            ps.setString(2, nomLimpio);
            ps.setString(3, apeLimpio);
            ps.setString(4, telLimpio);
            ps.setString(5, correoLimpio);
            ps.setString(6, PasswordUtil.hash(clave));
            return ps;
        }, khPer);
        int idPersona = khPer.getKey().intValue();

        KeyHolder khCli = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO cliente (idPersona, dni) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idPersona);
            ps.setString(2, dniLimpio);
            return ps;
        }, khCli);
        int idCliente = khCli.getKey().intValue();

        Persona per = new Persona();
        per.setIdPersona(idPersona);
        per.setIdCliente(idCliente);
        per.setNombre(nomLimpio);
        per.setApellido(apeLimpio);
        per.setTelefono(telLimpio);
        per.setCorreo(correoLimpio);
        per.setRolCodigo("CLIENTE");
        per.setRolNombre("Cliente");
        return per;
    }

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
}
