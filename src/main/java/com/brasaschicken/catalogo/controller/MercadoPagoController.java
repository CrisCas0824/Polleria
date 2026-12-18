package com.brasaschicken.catalogo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador de pagos con Mercado Pago (Checkout API: Yape y Tarjeta).
 */
@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "*")
public class MercadoPagoController {

    @Value("${mercadopago.public-key:}")
    private String publicKey;

    @Value("${mercadopago.access-token:}")
    private String accessToken;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newHttpClient();

    @GetMapping("/config")
    public Map<String, Object> config() {
        return Map.of("publicKey", publicKey, "habilitado", !publicKey.isBlank() && !accessToken.isBlank());
    }

    @PostMapping("/procesar")
    public ResponseEntity<?> procesarPago(@RequestBody Map<String, Object> body) {
        if (accessToken == null || accessToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Falta configurar mercadopago.access-token."));
        }
        try {
            String token = body.get("token") != null ? body.get("token").toString().trim() : "";
            if (token.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Token de pago invalido o faltante."));
            }
            String paymentMethodId = body.get("paymentMethodId") != null
                    ? body.get("paymentMethodId").toString().trim().toLowerCase() : "";
            if (!java.util.Set.of("yape", "visa", "master", "amex", "diners", "debvisa", "debmaster").contains(paymentMethodId)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Metodo de pago no permitido. Solo Yape o Tarjeta."));
            }
            int installments = body.get("installments") != null ? ((Number) body.get("installments")).intValue() : 1;
            if (installments < 1 || installments > 12) {
                return ResponseEntity.badRequest().body(Map.of("error", "Numero de cuotas invalido."));
            }
            if (body.get("amount") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "El monto es obligatorio."));
            }
            BigDecimal amount = new BigDecimal(body.get("amount").toString());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "El monto debe ser mayor que 0."));
            }
            String description = String.valueOf(body.getOrDefault("description", "Pedido BROS Chicken"));
            String email = String.valueOf(body.getOrDefault("email", "cliente@broschicken.pe"));
            if (!email.contains("@")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Correo del pagador invalido."));
            }

            Map<String, Object> payer = new LinkedHashMap<>();
            payer.put("email", email);
            if (body.get("identificationNumber") != null && !body.get("identificationNumber").toString().isBlank()) {
                payer.put("identification", Map.of(
                        "type", String.valueOf(body.getOrDefault("identificationType", "DNI")),
                        "number", body.get("identificationNumber").toString().trim()
                ));
            }

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("transaction_amount", amount);
            payload.put("token", token);
            payload.put("description", description);
            payload.put("installments", installments);
            payload.put("payment_method_id", paymentMethodId);
            payload.put("payer", payer);

            String jsonBody = mapper.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.mercadopago.com/v1/payments"))
                    .header("Authorization", "Bearer " + accessToken.trim())
                    .header("Content-Type", "application/json")
                    .header("X-Idempotency-Key", UUID.randomUUID().toString())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode root = mapper.readTree(response.body());

            if (response.statusCode() >= 400) {
                String msg = root.has("message") ? root.get("message").asText() : "Error al procesar el pago.";
                return ResponseEntity.badRequest().body(Map.of("error", msg, "detalle", root));
            }
            String status = root.path("status").asText();
            if ("rejected".equalsIgnoreCase(status)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Pago rechazado (" + root.path("status_detail").asText() + "). Verifica los datos."));
            }

            return ResponseEntity.ok(Map.of(
                    "id", root.path("id").asText(),
                    "status", status,
                    "statusDetail", root.path("status_detail").asText(),
                    "paymentMethodId", root.path("payment_method_id").asText()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
