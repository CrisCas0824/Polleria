package com.brasaschicken.controller;

import com.brasaschicken.core.SesionHelper;
import com.brasaschicken.service.AdminService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("Solo el Administrador puede acceder.");
        return ResponseEntity.ok(service.obtenerDashboard());
    }

    @GetMapping("/usuarios")
    public ResponseEntity<?> usuarios(HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(Map.of(
                "usuarios", service.listarUsuarios(),
                "roles", service.listarRoles(),
                "sedes", service.listarSedesAdmin()
        ));
    }

    @PostMapping("/usuarios")
    public ResponseEntity<?> crearUsuario(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        try {
            Integer idSede = body.get("idSede") != null && !body.get("idSede").toString().isEmpty()
                    ? Integer.valueOf(body.get("idSede").toString()) : null;
            service.crearUsuario(
                    ((Number) body.get("idRol")).intValue(),
                    idSede,
                    (String) body.get("turno"),
                    (String) body.get("nombre"),
                    (String) body.get("apellido"),
                    (String) body.get("telefono"),
                    (String) body.get("correo"),
                    (String) body.get("clave")
            );
            return ResponseEntity.ok(Map.of("ok", "Usuario creado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/usuarios/{idPersona}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable int idPersona, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        try {
            Integer idSede = body.get("idSede") != null && !body.get("idSede").toString().isEmpty()
                    ? Integer.valueOf(body.get("idSede").toString()) : null;
            service.actualizarUsuario(
                    idPersona,
                    ((Number) body.get("idRol")).intValue(),
                    idSede,
                    (String) body.get("turno"),
                    (String) body.get("nombre"),
                    (String) body.get("apellido"),
                    (String) body.get("telefono"),
                    (String) body.get("correo"),
                    (String) body.get("clave")
            );
            return ResponseEntity.ok(Map.of("ok", "Usuario actualizado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/usuarios/{idPersona}/estado")
    public ResponseEntity<?> estadoUsuario(@PathVariable int idPersona, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        service.cambiarEstadoUsuario(idPersona, Boolean.TRUE.equals(body.get("estado")));
        return ResponseEntity.ok(Map.of("ok", "Estado actualizado."));
    }

    @PatchMapping("/empleados/{idEmpleado}/turno")
    public ResponseEntity<?> turnoEmpleado(@PathVariable int idEmpleado, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        service.cambiarTurnoEmpleado(idEmpleado, (String) body.get("turno"));
        return ResponseEntity.ok(Map.of("ok", "Turno actualizado."));
    }

    @PatchMapping("/usuarios/{idPersona}/reset-clave")
    public ResponseEntity<?> resetClave(@PathVariable int idPersona, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        String nueva = service.resetearClaveUsuario(idPersona);
        return ResponseEntity.ok(Map.of("ok", "Contrasena reseteada a: " + nueva, "nuevaClave", nueva));
    }

    @DeleteMapping("/usuarios/{idPersona}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable int idPersona, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        try {
            service.eliminarUsuarioSiSinOperaciones(idPersona);
            return ResponseEntity.ok(Map.of("ok", "Usuario eliminado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/sedes")
    public ResponseEntity<?> sedes(HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(service.listarSedesAdmin());
    }

    @PutMapping("/sedes/{idSede}")
    public ResponseEntity<?> actualizarSede(@PathVariable int idSede, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        try {
            service.actualizarSede(
                    idSede,
                    (String) body.get("nombre"),
                    (String) body.get("ubicacion"),
                    (String) body.get("telefono"),
                    (String) body.get("horario"),
                    Boolean.TRUE.equals(body.get("estado"))
            );
            return ResponseEntity.ok(Map.of("ok", "Sede actualizada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/sedes/{idSede}/mesas")
    public ResponseEntity<?> listarMesasSede(@PathVariable int idSede, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(service.listarMesasSede(idSede));
    }

    @PostMapping("/sedes/{idSede}/mesas")
    public ResponseEntity<?> crearMesaSede(@PathVariable int idSede, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        try {
            int numero = body.get("numero") != null ? ((Number) body.get("numero")).intValue() : 0;
            int capacidad = body.get("capacidad") != null ? ((Number) body.get("capacidad")).intValue() : 4;
            service.crearMesaSede(idSede, numero, capacidad);
            return ResponseEntity.ok(Map.of("ok", "Mesa agregada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/mesas/{idMesa}")
    public ResponseEntity<?> eliminarMesaSede(@PathVariable int idMesa, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        try {
            service.eliminarMesaSede(idMesa);
            return ResponseEntity.ok(Map.of("ok", "Mesa eliminada."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/operaciones")
    public ResponseEntity<?> operaciones(
            @RequestParam(required = false) Integer idSede,
            @RequestParam(required = false) String tipo,
            HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(service.listarOperacionesGlobal(idSede, tipo));
    }

    @GetMapping("/configuracion")
    public ResponseEntity<?> configuracion(HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(Map.of(
                "series", service.listarSeries(),
                "dashboard", service.obtenerDashboard()
        ));
    }

    @PutMapping("/series")
    public ResponseEntity<?> actualizarSeries(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdmin(session)) return SesionHelper.denegado("No autorizado.");
        try {
            service.actualizarSeries((String) body.get("serieBoleta"), (String) body.get("serieFactura"));
            return ResponseEntity.ok(Map.of("ok", "Series actualizadas correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
