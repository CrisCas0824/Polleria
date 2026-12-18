package com.brasaschicken.salon;

import com.brasaschicken.core.SesionHelper;
import com.brasaschicken.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.env.Environment;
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
    private final Environment env;
    private final JdbcTemplate db;
    private final HttpServletRequest request;

    private final AuthService auth;
    public AccesoSalon(Environment env, JdbcTemplate db, HttpServletRequest request, AuthService auth) {
        this.auth=auth;
        this.env=env;
        this.db=db;
        this.request=request;
    }

    private void verificarModo() {
        if (!env.matchesProfiles("salon-demo") || !Set.of("127.0.0.1","::1","0:0:0:0:0:0:0:1").contains(request.getRemoteAddr()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private ResponseStatusException denegado() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    private Usuario buscar(String correo, String rol) {
        return db.query("""
            SELECT e.idEmpleado,e.idSede,r.codigo
            FROM persona p JOIN rol r USING(idRol) JOIN empleado e USING(idPersona)
            JOIN sede s ON s.idSede=e.idSede
            WHERE p.correo=? AND r.codigo=? AND p.estado=1 AND s.estado=1
            AND p.contrasena='SIN_ACCESO_SALON_DEMO'
            """,(rs,i)->new Usuario(rs.getInt(1),rs.getInt(2),rs.getString(3)),correo,rol)
            .stream().findFirst().orElseThrow(this::denegado);
    }

    // Solo para la demostración local. Nunca se leen contraseñas de persona ni de MySQL.
    @GetMapping("/demostracion")
    public ResponseEntity<List<Credenciales>> demostracion() {
        verificarModo();
        var cuentas=new ArrayList<Credenciales>();
        if (env.getProperty("salon.demo.mostrar-accesos",Boolean.class,false)) {
            for (String perfil : List.of("mesero","cocina")) {
                String clave=env.getProperty("salon.demo."+perfil,"");
                if (clave.length()>=10) cuentas.add(new Credenciales(perfil+"@prueba.com",clave));
            }
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(cuentas);
    }

    public boolean esDemo(String correo) {
        return env.matchesProfiles("salon-demo") && Set.of("mesero@prueba.com","cocina@prueba.com").contains(correo);
    }

    @PostMapping
    public ResponseEntity<Map<String,Object>> entrar(@RequestBody Credenciales datos) {
        if(!esDemo(Objects.toString(datos.correo(),"").strip().toLowerCase(Locale.ROOT))) {
            var persona=auth.autenticarDesdeBD(datos.correo(),datos.clave());
            if(persona==null || persona.getIdEmpleado()==null || persona.getIdSede()==null) throw denegado();
            var u=activo(persona.getIdEmpleado(),persona.getRolCodigo(),persona.getIdSede());
            var sesion=request.getSession(true);
            request.changeSessionId();
            sesion.setAttribute(SesionHelper.SESION_EMPLEADO,u.empleado());
            sesion.setAttribute(SesionHelper.SESION_ROL,u.rol());
            sesion.setAttribute(SesionHelper.SESION_SEDE,u.sede());
            sesion.setAttribute(SesionHelper.SESION_NOMBRE,persona.getNombreCompleto());
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("usuario",u));
        }
        verificarModo();
        String correo=Objects.toString(datos.correo(),"").strip().toLowerCase(Locale.ROOT);
        String rol=switch(correo) {
            case "mesero@prueba.com" -> "MESERO";
            case "cocina@prueba.com" -> "COCINA";
            default -> throw denegado();
        };
        String clave=env.getProperty("salon.demo."+rol.toLowerCase(Locale.ROOT),"");
        if (clave.length()<10 || clave.equals(env.getProperty("salon.demo."+(rol.equals("MESERO")?"cocina":"mesero"))))
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        if (!MessageDigest.isEqual(clave.getBytes(StandardCharsets.UTF_8),
                Objects.toString(datos.clave(),"").getBytes(StandardCharsets.UTF_8))) throw denegado();
        Usuario usuario=buscar(correo,rol);
        sesiones.values().removeIf(s->!s.vence().isAfter(Instant.now()));
        byte[] bytes=new byte[32];
        random.nextBytes(bytes);
        String token=HexFormat.of().formatHex(bytes);
        sesiones.put(token,new Sesion(usuario,Instant.now().plusSeconds(7200)));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("token",token,"usuario",usuario));
    }

    private String token() {
        String valor=request.getHeader("Authorization");
        if (valor==null || !valor.startsWith("Bearer ")) throw denegado();
        return valor.substring(7);
    }

    private Usuario activo(int empleado,String rol,int sede) {
        if(!"MESERO".equals(rol) && !"COCINA".equals(rol)) throw denegado();
        var activos=db.queryForList("""
            SELECT e.idEmpleado FROM empleado e JOIN persona p USING(idPersona)
            JOIN rol r USING(idRol) JOIN sede s ON s.idSede=e.idSede
            WHERE e.idEmpleado=? AND r.codigo=? AND e.idSede=? AND p.estado=1 AND s.estado=1
            """,empleado,rol,sede);
        if(activos.isEmpty()) throw denegado();
        return new Usuario(empleado,sede,rol);
    }

    @GetMapping
    public Usuario actual() {
        if(request.getHeader("Authorization")==null) {
            var sesion=request.getSession(false);
            if(sesion==null || !(sesion.getAttribute(SesionHelper.SESION_EMPLEADO) instanceof Number emp)
                    || !(sesion.getAttribute(SesionHelper.SESION_SEDE) instanceof Number sede)) throw denegado();
            return activo(emp.intValue(),SesionHelper.getRol(sesion),sede.intValue());
        }
        verificarModo();
        String llave=token();
        Sesion sesion=sesiones.get(llave);
        if (sesion==null || !sesion.vence().isAfter(Instant.now())) {
            sesiones.remove(llave);
            throw denegado();
        }
        Usuario u=sesion.usuario();
        String correo=u.rol().equals("MESERO")?"mesero@prueba.com":"cocina@prueba.com";
        if (!u.equals(buscar(correo,u.rol()))) throw denegado();
        return u;
    }

    public Usuario exigir(int sede,String rol) {
        Usuario u=actual();
        if (u.sede()!=sede || (rol!=null && !rol.equals(u.rol())))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return u;
    }

    @DeleteMapping
    public void salir() {
        if(request.getHeader("Authorization")!=null) sesiones.remove(token());
        else if(request.getSession(false)!=null) request.getSession(false).invalidate();
    }
}
