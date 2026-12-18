package com.brasaschicken.controller;

import static com.brasaschicken.core.SesionHelper.*;

import com.brasaschicken.core.SesionHelper;
import com.brasaschicken.service.PedidoDeliveryService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PedidoDeliveryController {

    private final PedidoDeliveryService service;

    public PedidoDeliveryController(PedidoDeliveryService service) {
        this.service = service;
    }

    @GetMapping("/despachos")
    public ResponseEntity<?> listarDespachos(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!SesionHelper.esAdminOGerente(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(service.listarDespachos(idSede));
    }

    @GetMapping("/repartidores")
    public ResponseEntity<?> listarRepartidores(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!SesionHelper.esAdminOGerente(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(service.listarRepartidores(idSede));
    }

    @PostMapping("/despachos/{idDelivery}/asignar")
    public ResponseEntity<?> asignarRepartidor(@PathVariable int idDelivery, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!SesionHelper.esAdminOGerente(session)) return SesionHelper.denegado("No autorizado.");
        try {
            service.asignarRepartidor(idDelivery, ((Number) body.get("idEmpleado")).intValue());
            return ResponseEntity.ok(Map.of("ok", "Repartidor asignado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/despachos/{idDelivery}/estado")
    public ResponseEntity<?> cambiarEstadoDelivery(@PathVariable int idDelivery, @RequestBody Map<String, Object> body, HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"ADMINISTRADOR".equals(rol) && !"GERENTE".equals(rol) && !"REPARTIDOR".equals(rol)) {
            return SesionHelper.denegado("No autorizado.");
        }
        try {
            BigDecimal montoRecibido = body.get("montoRecibido") != null && !body.get("montoRecibido").toString().isEmpty()
                    ? new BigDecimal(body.get("montoRecibido").toString()) : null;
            service.cambiarEstadoDelivery(idDelivery, (String) body.get("estado"), montoRecibido);
            return ResponseEntity.ok(Map.of("ok", "Estado de despacho actualizado."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/repartidor/entregas")
    public ResponseEntity<?> entregasRepartidor(HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"REPARTIDOR".equals(rol) && !"ADMINISTRADOR".equals(rol) && !"GERENTE".equals(rol)) {
            return SesionHelper.denegado("Inicia sesion como Repartidor.");
        }
        int idEmpleado = session.getAttribute(SESION_EMPLEADO) != null
                ? ((Number) session.getAttribute(SESION_EMPLEADO)).intValue() : 6;
        return ResponseEntity.ok(service.listarEntregasRepartidor(idEmpleado));
    }

    @GetMapping("/auditoria")
    public ResponseEntity<?> listarAuditoria(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!SesionHelper.esAdminOGerente(session)) return SesionHelper.denegado("No autorizado.");
        return ResponseEntity.ok(service.listarAuditoria(idSede));
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/pedidos")
    public ResponseEntity<?> registrarPedido(@RequestBody Map<String, Object> body, HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Inicia sesion para confirmar tu pedido."));
        }
        try {
            int idCliente = session.getAttribute(SESION_CLIENTE) != null
                    ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
            int idSede = ((Number) body.get("idSede")).intValue();
            String modalidad = (String) body.get("modalidad");
            String metodo = (String) body.get("metodoPago");
            String dir = (String) body.get("direccion");
            String ref = (String) body.get("referencia");
            String tel = (String) body.get("telefono");
            String codOp = body.get("codigoOperacion") != null ? body.get("codigoOperacion").toString() : null;
            List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
            return ResponseEntity.ok(service.registrarPedidoWeb(idCliente, idSede, modalidad, metodo, dir, ref, tel, codOp, items));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/pedidos/mios")
    public ResponseEntity<?> misPedidos(HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Inicia sesion."));
        }
        int idCliente = session.getAttribute(SESION_CLIENTE) != null
                ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
        return ResponseEntity.ok(service.listarPedidosCliente(idCliente));
    }
}
