package com.brasaschicken.controller;

import com.brasaschicken.service.OperacionService;

import com.brasaschicken.core.PasswordUtil;
import com.brasaschicken.core.SesionHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/salon/sesion")
public class AccesoSalon {
    public record Usuario(int empleado, int sede, String rol) {}
    public record Credenciales(String correo, String clave) {}
    private record Sesion(Usuario usuario, Instant vence) {}
    private final Map<String,Sesion> sesiones = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final JdbcTemplate db;
    private final HttpServletRequest request;

    public AccesoSalon(JdbcTemplate db, HttpServletRequest request) {
        this.db=db;
        this.request=request;
    }

    private ResponseStatusException denegado() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    private Usuario buscarActivo(int idEmpleado, String rol) {
        return db.query("""
            SELECT e.idEmpleado,e.idSede,r.codigo
            FROM persona p JOIN rol r USING(idRol) JOIN empleado e USING(idPersona)
            JOIN sede s ON s.idSede=e.idSede
            WHERE e.idEmpleado=? AND r.codigo=? AND p.estado=1 AND s.estado=1
            """,(rs,i)->new Usuario(rs.getInt(1),rs.getInt(2),rs.getString(3)),idEmpleado,rol)
            .stream().findFirst().orElseThrow(this::denegado);
    }

    @PostMapping
    public ResponseEntity<Map<String,Object>> entrar(@RequestBody Credenciales datos) {
        String correo=Objects.toString(datos.correo(),"").strip().toLowerCase(Locale.ROOT);
        String clave=Objects.toString(datos.clave(),"");
        if (correo.isEmpty() || clave.isEmpty()) throw denegado();
        List<Map<String,Object>> filas = db.queryForList("""
            SELECT e.idEmpleado,e.idSede,r.codigo AS rol,CONCAT(p.nombre,' ',p.apellido) AS nombre,p.contrasena
            FROM persona p JOIN rol r USING(idRol) JOIN empleado e USING(idPersona)
            JOIN sede s ON s.idSede=e.idSede
            WHERE LOWER(p.correo)=? AND r.codigo IN ('MESERO','COCINA')
            AND p.estado=1 AND s.estado=1
            """, correo);
        if (filas.isEmpty()) throw denegado();
        Map<String,Object> fila = filas.get(0);
        if (!PasswordUtil.matches(clave, Objects.toString(fila.get("contrasena"), ""))) throw denegado();
        Usuario usuario = new Usuario(
            ((Number) fila.get("idEmpleado")).intValue(),
            ((Number) fila.get("idSede")).intValue(),
            String.valueOf(fila.get("rol"))
        );
        HttpSession httpSession = request.getSession(true);
        httpSession.setAttribute(SesionHelper.SESION_ROL, usuario.rol());
        httpSession.setAttribute(SesionHelper.SESION_NOMBRE, String.valueOf(fila.get("nombre")));
        httpSession.setAttribute(SesionHelper.SESION_SEDE, usuario.sede());
        httpSession.setAttribute(SesionHelper.SESION_EMPLEADO, usuario.empleado());

        sesiones.values().removeIf(s->!s.vence().isAfter(Instant.now()));
        byte[] bytes=new byte[32];
        random.nextBytes(bytes);
        String token=HexFormat.of().formatHex(bytes);
        sesiones.put(token,new Sesion(usuario,Instant.now().plusSeconds(7200)));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("token",token,"usuario",usuario));
    }

    private String tokenOpcional() {
        String valor=request.getHeader("Authorization");
        if (valor==null || !valor.startsWith("Bearer ")) return null;
        return valor.substring(7);
    }

    @GetMapping
    public Usuario actual() {
        String llave=tokenOpcional();
        if (llave!=null) {
            Sesion sesion=sesiones.get(llave);
            if (sesion!=null && sesion.vence().isAfter(Instant.now())) {
                Usuario u=sesion.usuario();
                return buscarActivo(u.empleado(), u.rol());
            }
            sesiones.remove(llave);
        }
        HttpSession httpSession = request.getSession(false);
        if (httpSession != null) {
            Object rolObj = httpSession.getAttribute(SesionHelper.SESION_ROL);
            Object empObj = httpSession.getAttribute(SesionHelper.SESION_EMPLEADO);
            if (rolObj != null && empObj instanceof Number empNum) {
                String rol = rolObj.toString().toUpperCase(Locale.ROOT);
                if ("MESERO".equals(rol) || "COCINA".equals(rol)) {
                    return buscarActivo(empNum.intValue(), rol);
                }
            }
        }
        throw denegado();
    }

    public Usuario exigir(int sede,String rol) {
        Usuario u=actual();
        if (u.sede()!=sede || (rol!=null && !rol.equals(u.rol())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return u;
    }

    @DeleteMapping
    public void salir() {
        String llave=tokenOpcional();
        if (llave!=null) sesiones.remove(llave);
        HttpSession httpSession = request.getSession(false);
        if (httpSession != null) httpSession.invalidate();
    }
}

