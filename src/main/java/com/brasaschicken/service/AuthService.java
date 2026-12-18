package com.brasaschicken.service;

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

    @org.springframework.beans.factory.annotation.Autowired
    private org.springframework.core.env.Environment entorno;

    public Integer empleadoDePractica(String rol,int sede) {
        if(!entorno.matchesProfiles("salon-demo")) return null;
        return jdbc.queryForList("""
            SELECT e.idEmpleado FROM empleado e JOIN persona p USING(idPersona) JOIN rol r USING(idRol)
            WHERE r.codigo=? AND e.idSede=? AND p.estado=1 AND p.contrasena='SIN_ACCESO_SALON_DEMO'
            AND p.correo=? LIMIT 1
            """,Integer.class,rol,sede,rol.toLowerCase(java.util.Locale.ROOT)+"@prueba.com").stream().findFirst().orElse(null);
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
        if ("SIN_ACCESO_SALON_DEMO".equals(claveBd) || "SIN_ACCESO".equals(claveBd) || !clave.equals(claveBd)) {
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
            case "MESERO", "COCINA" -> "salon/index.html";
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
            ps.setString(6, clave);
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
}
