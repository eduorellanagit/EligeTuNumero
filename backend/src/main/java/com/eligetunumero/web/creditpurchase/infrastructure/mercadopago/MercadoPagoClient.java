package com.eligetunumero.web.creditpurchase.infrastructure.mercadopago;

import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.creditpurchase.domain.port.PasarelaPago;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import java.net.http.HttpClient;
import java.time.Duration;

@Component
@Slf4j
public class MercadoPagoClient implements PasarelaPago {

    private final RestClient restClient;
    private final String webhookSecret;
    private final String frontendUrl;

    private final boolean validarFirma;

    public MercadoPagoClient(
            @Value("${mercadopago.base-url}") String baseUrl,
            @Value("${mercadopago.access-token}") String accessToken,
            @Value("${mercadopago.webhook-secret}") String webhookSecret,
            @Value("${app.frontend-url}") String frontendUrl,
            @Value("${mercadopago.validar-firma:true}") boolean validarFirma
    ) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .build();

        this.webhookSecret = webhookSecret == null ? "" : webhookSecret.trim();
        this.frontendUrl = frontendUrl;
        this.validarFirma = validarFirma;
    }

    // ------------------------------------------------------------------
    // 1) Crear la orden  ->  POST /v1/orders
    // ------------------------------------------------------------------
    @Override
    public OrdenCreada crearOrden (UUID compraId, CreditPlan plan, String emailComprador) {

        // Mercado Pago pide los montos como texto con 2 decimales
        String monto = plan.getPrecio().setScale(2, RoundingMode.HALF_UP).toPlainString();

        // --- Removi esto: <String, Object> que estaba en medio del Map.of ()
        Map<String, Object> body = Map.of (

                "type", "online",                         // en Checkout Pro siempre "online"
                "processing_mode", "manual",              // en Checkout Pro siempre "manual"
                "total_amount", monto,                    // debe ser la suma de los ítems
                "external_reference", compraId.toString(),// así reconocemos la compra después
                "expiration_time", "P1D",                 // la orden vive 1 día (formato ISO 8601)
                "payer", Map.of("email", emailComprador),
                "items", List.of(Map.of(
                        "title", "Plan " + plan.name() + " (" + plan.getRifasIncluidas() + " rifas)",
                        "unit_price", monto,
                        "quantity", 1
                )),

                // a dónde vuelve el comprador. OJO: solo sirve para mostrar un mensaje, los créditos
                // se acreditan únicamente desde el webhook.
                "config", Map.of("online", Map.of(
                        "success_url", frontendUrl + "/me.html?pago=ok",
                        "failure_url", frontendUrl + "/me.html?pago=error",
                        "pending_url", frontendUrl + "/me.html?pago=pendiente",
                        "auto_return", "approved"
                ))
        );

        try {
            OrderResponse response = restClient.post()
                    .uri("/v1/orders")
                    // misma compra => misma clave: si se reintenta, Mercado Pago no crea una orden duplicada
                    .header("X-Idempotency-Key", compraId.toString())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(OrderResponse.class);

            if (response == null || response.id() == null || response.checkoutUrl() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Respuesta inválida del proveedor de pago");
            }
            return new OrdenCreada(response.id(), response.checkoutUrl());

        } catch (RestClientResponseException e) {
            log.error("Mercado Pago rechazó crear la orden: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo iniciar el pago");
        } catch (ResourceAccessException e) {
            log.error("Mercado Pago no respondió a tiempo: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Mercado Pago no responde, probá de nuevo");
        }
    }

    // ------------------------------------------------------------------
    // 2) Consultar la orden  ->  GET /v1/orders/{id}
    // ------------------------------------------------------------------
    @Override
    public OrdenConsultada consultarOrden(String orderId) {
        try {
            OrderResponse response = restClient.get()
                    .uri("/v1/orders/{id}", orderId)
                    .retrieve()
                    .body(OrderResponse.class);

            if (response == null || response.id() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Respuesta inválida del proveedor de pago");
            }
            return new OrdenConsultada(
                    response.id(),
                    response.status(),
                    response.statusDetail(),
                    response.totalAmount() == null ? null : new BigDecimal(response.totalAmount()),
                    response.externalReference()
            );
        } catch (RestClientResponseException e) {
            log.error("Mercado Pago no devolvió la orden {}: {} {}", orderId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo consultar el pago");
        } catch (ResourceAccessException e) {
            log.error("Mercado Pago no respondió a tiempo: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Mercado Pago no responde, probá de nuevo");
        }
    }

    // ------------------------------------------------------------------
    // 3) Validar la firma del webhook (header x-signature = "ts=...,v1=...")
    // ------------------------------------------------------------------
    @Override
    public boolean firmaValida(String xSignature, String xRequestId, String dataId) {

        if (!validarFirma) {
            log.warn("Validación de firma DESACTIVADA (solo para pruebas)");
            return true;
        }

        if (xSignature == null || xRequestId == null || dataId == null) {
            return false;
        }

        String ts = null;
        String v1 = null;
        for (String parte : xSignature.split(",")) {
            String[] clave = parte.trim().split("=", 2);
            if (clave.length == 2 && clave[0].equals("ts")) { ts = clave[1]; }
            if (clave.length == 2 && clave[0].equals("v1")) { v1 = clave[1]; }
        }
        if (ts == null || v1 == null) {
            return false;
        }

        // La documentación pide el id en minúscula si es alfanumérico; se prueban las dos formas por si acaso.
        return firmaCoincide(dataId, xRequestId, ts, v1) || firmaCoincide(dataId.toLowerCase(), xRequestId, ts, v1);
    }

    private boolean firmaCoincide(String dataId, String xRequestId, String ts, String v1) {
        try {
            String manifiesto = "id:" + dataId + ";request-id:" + xRequestId + ";ts:" + ts + ";";

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String calculada = HexFormat.of().formatHex(mac.doFinal(manifiesto.getBytes(StandardCharsets.UTF_8)));

            // comparación en tiempo constante
            return MessageDigest.isEqual(
                    calculada.getBytes(StandardCharsets.UTF_8),
                    v1.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
            );
        } catch (GeneralSecurityException e) {
            return false;
        }
    }

    // Solo los campos de la respuesta de Mercado Pago que usamos (el resto se ignora)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record OrderResponse(
            String id,
            String status,
            @JsonProperty("status_detail") String statusDetail,
            @JsonProperty("total_amount") String totalAmount,
            @JsonProperty("external_reference") String externalReference,
            @JsonProperty("checkout_url") String checkoutUrl
    ) {}
}

