package com.brasaschicken.modulo4.controller;

import com.brasaschicken.modulo4.service.CajaComprobanteService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.HashMap;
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

/**
 * Controlador REST del Modulo 4: Caja, Pagos y Comprobantes.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CajaComprobanteController {

    private static final String SESION_ROL = "M2_ROL";

    private final CajaComprobanteService service;

    public CajaComprobanteController(CajaComprobanteService service) {
        this.service = service;
    }

    private boolean autorizado(HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        return "ADMINISTRADOR".equals(rol) || "GERENTE".equals(rol) || "CAJERO".equals(rol);
    }

    private ResponseEntity<?> denegado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "No autorizado."));
    }

    @GetMapping("/caja/estado")
    public ResponseEntity<?> estadoCaja(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!autorizado(session)) return denegado();
        Map<String, Object> out = new HashMap<>();
        out.put("cajaActiva", service.cajaActiva(idSede));
        out.put("cajeros", service.listarCajeros(idSede));
        out.put("pendientes", service.listarOperacionesPendientes(idSede));
        out.put("porLiquidar", service.listarDeliveriesPorLiquidar(idSede));
        out.put("pagos", service.listarPagos(idSede));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/caja/abrir")
    public ResponseEntity<?> abrirCaja(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!autorizado(session)) return denegado();
        try {
            service.abrirCaja(
                    ((Number) body.get("idSede")).intValue(),
                    ((Number) body.get("idCajero")).intValue(),
                    new BigDecimal(body.get("fondoInicial").toString())
            );
            return ResponseEntity.ok(Map.of("ok", "Caja abierta correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/caja/cerrar")
    public ResponseEntity<?> cerrarCaja(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!autorizado(session)) return denegado();
        try {
            service.cerrarCaja(
                    ((Number) body.get("idSesionCaja")).intValue(),
                    new BigDecimal(body.get("efectivoContado").toString())
            );
            return ResponseEntity.ok(Map.of("ok", "Caja cerrada y arqueada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/caja/cobrar")
    public ResponseEntity<?> cobrar(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!autorizado(session)) return denegado();
        try {
            BigDecimal montoRec = body.get("montoRecibido") != null && !body.get("montoRecibido").toString().isEmpty()
                    ? new BigDecimal(body.get("montoRecibido").toString()) : null;
            service.registrarPagoCaja(
                    ((Number) body.get("idOperacion")).intValue(),
                    ((Number) body.get("idSesionCaja")).intValue(),
                    (String) body.get("metodoPago"),
                    montoRec,
                    (String) body.get("codigoTransaccion")
            );
            return ResponseEntity.ok(Map.of("ok", "Cobro registrado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/caja/liquidar/{idOperacion}")
    public ResponseEntity<?> liquidarDelivery(@PathVariable int idOperacion, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!autorizado(session)) return denegado();
        try {
            service.liquidarDeliveryEnCaja(idOperacion, ((Number) body.get("idSesionCaja")).intValue());
            return ResponseEntity.ok(Map.of("ok", "Entrega liquidada en caja correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/comprobantes")
    public ResponseEntity<?> listarComprobantes(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!autorizado(session)) return denegado();
        return ResponseEntity.ok(Map.of(
                "sinComprobante", service.listarPagosSinComprobante(idSede),
                "comprobantes", service.listarComprobantes(idSede)
        ));
    }

    @PostMapping("/comprobantes/emitir")
    public ResponseEntity<?> emitir(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!autorizado(session)) return denegado();
        try {
            return ResponseEntity.ok(service.emitirComprobante(
                    ((Number) body.get("idPago")).intValue(),
                    (String) body.get("tipoComprobante"),
                    (String) body.get("docCliente")
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/comprobantes/{idComprobante}/anular")
    public ResponseEntity<?> anular(@PathVariable int idComprobante, HttpSession session) {
        if (!autorizado(session)) return denegado();
        try {
            service.anularComprobante(idComprobante);
            return ResponseEntity.ok(Map.of("ok", "Comprobante anulado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
