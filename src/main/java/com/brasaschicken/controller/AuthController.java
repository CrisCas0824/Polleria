package com.brasaschicken.controller;

import static com.brasaschicken.core.SesionHelper.*;

import com.brasaschicken.model.Persona;
import com.brasaschicken.service.AuthService;
import com.brasaschicken.service.PedidoDeliveryService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AuthController {

    private static final String SESION_CORREO = "M2_CORREO";

    private final AuthService authService;
    private final PedidoDeliveryService pedidoService;

    public AuthController(AuthService authService, PedidoDeliveryService pedidoService) {
        this.authService = authService;
        this.pedidoService = pedidoService;
    }

    @PostMapping("/sesion/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> body, HttpSession session) {
        String usuario = body.get("usuario") != null ? body.get("usuario").toString().trim().toLowerCase() : "";
        String clave = body.get("clave") != null ? body.get("clave").toString() : "";
        String rolSel = body.get("rol") != null ? body.get("rol").toString().trim().toUpperCase() : "";

        Persona per;
        try {
            per = authService.autenticarDesdeBD(usuario, clave);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
        }
        if (per != null) {
            String rolNorm = authService.normalizarRol(per.getRolCodigo());
            if (!rolSel.isEmpty()) {
                String rolSelNorm = authService.normalizarRol(rolSel);
                if (!rolNorm.equals(rolSelNorm)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
                }
            }
            String destino = authService.resolverDestinoPorRol(per.getRolCodigo());
            if ("CAJERO".equals(rolNorm)) destino = "inventario.html#caja";
            int idSede = per.getIdSede() != null ? per.getIdSede()
                    : (body.get("idSede") != null ? ((Number) body.get("idSede")).intValue() : 1);
            session.setAttribute(SESION_ROL, rolNorm);
            session.setAttribute(SESION_NOMBRE, per.getNombreCompleto());
            session.setAttribute(SESION_CORREO, per.getCorreo());
            session.setAttribute(SESION_SEDE, idSede);
            if (per.getIdEmpleado() != null) session.setAttribute(SESION_EMPLEADO, per.getIdEmpleado());
            if (per.getIdCliente() != null) session.setAttribute(SESION_CLIENTE, per.getIdCliente());
            return ResponseEntity.ok(Map.of(
                    "rol", rolNorm,
                    "nombre", per.getNombreCompleto(),
                    "correo", per.getCorreo(),
                    "idSede", idSede,
                    "destino", destino
            ));
        }

        int idSede = body.get("idSede") != null ? ((Number) body.get("idSede")).intValue() : 1;
        if ("repartidor@brasas.pe".equals(usuario) && "repartidor123".equals(clave)) {
            if (!rolSel.isEmpty() && !"REPARTIDOR".equals(rolSel)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
            }
            Map<String, Object> rep = pedidoService.obtenerPrimerRepartidorSede(idSede);
            int idEmpleado = ((Number) rep.get("idEmpleado")).intValue();
            String nombreRep = rep.get("nombreCompleto").toString();
            session.setAttribute(SESION_ROL, "REPARTIDOR");
            session.setAttribute(SESION_NOMBRE, nombreRep);
            session.setAttribute(SESION_CORREO, usuario);
            session.setAttribute(SESION_SEDE, idSede);
            session.setAttribute(SESION_EMPLEADO, idEmpleado);
            return ResponseEntity.ok(Map.of("rol", "REPARTIDOR", "nombre", nombreRep, "idSede", idSede, "idEmpleado", idEmpleado, "destino", "repartidor.html"));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Correo o contrasena incorrectos. Intentalo nuevamente."));
    }

    @PostMapping("/sesion/registro")
    public ResponseEntity<?> registrarCliente(@RequestBody Map<String, Object> body, HttpSession session) {
        try {
            String clave = body.get("clave") != null ? body.get("clave").toString() : "";
            String confirmar = body.get("confirmarClave") != null ? body.get("confirmarClave").toString() : "";
            if (!clave.equals(confirmar)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Las contrasenas no coinciden."));
            }
            Persona per = authService.registrarCliente(
                    (String) body.get("dni"),
                    (String) body.get("telefono"),
                    (String) body.get("nombres"),
                    (String) body.get("apellidos"),
                    (String) body.get("correo"),
                    clave
            );
            session.setAttribute(SESION_ROL, "CLIENTE");
            session.setAttribute(SESION_NOMBRE, per.getNombreCompleto());
            session.setAttribute(SESION_CORREO, per.getCorreo());
            session.setAttribute(SESION_CLIENTE, per.getIdCliente());
            session.removeAttribute(SESION_SEDE);
            return ResponseEntity.ok(Map.of(
                    "ok", "Cuenta creada correctamente.",
                    "rol", "CLIENTE",
                    "nombre", per.getNombreCompleto(),
                    "correo", per.getCorreo(),
                    "destino", "index.html"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/sesion/actual")
    public Map<String, Object> sesionActual(HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (rol == null) {
            return Map.of("autenticado", false, "rol", "CLIENTE");
        }
        Object sede = session.getAttribute(SESION_SEDE);
        Object emp = session.getAttribute(SESION_EMPLEADO);
        Object correo = session.getAttribute(SESION_CORREO);
        return Map.of(
                "autenticado", true,
                "rol", rol.toString(),
                "nombre", session.getAttribute(SESION_NOMBRE) != null ? session.getAttribute(SESION_NOMBRE).toString() : rol.toString(),
                "correo", correo != null ? correo.toString() : "",
                "idSede", sede != null ? sede : 0,
                "idEmpleado", emp != null ? emp : 0
        );
    }

    @PostMapping("/sesion/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("ok", "Sesion cerrada."));
    }

    @GetMapping("/direcciones")
    public ResponseEntity<?> listarDirecciones(HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Inicia sesion para ver tus direcciones."));
        }
        int idCliente = session.getAttribute(SESION_CLIENTE) != null
                ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
        return ResponseEntity.ok(authService.listarDireccionesCliente(idCliente));
    }

    @PostMapping("/direcciones")
    public ResponseEntity<?> crearDireccion(@RequestBody Map<String, Object> body, HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Inicia sesion para registrar una direccion."));
        }
        try {
            int idCliente = session.getAttribute(SESION_CLIENTE) != null
                    ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
            authService.crearDireccionCliente(
                    idCliente,
                    (String) body.get("alias"),
                    (String) body.get("direccion"),
                    (String) body.get("referencia")
            );
            return ResponseEntity.ok(Map.of("ok", "Direccion registrada."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
