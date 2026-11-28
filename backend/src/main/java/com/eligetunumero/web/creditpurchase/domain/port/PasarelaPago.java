package com.eligetunumero.web.creditpurchase.domain.port;

import com.eligetunumero.web.common.enums.CreditPlan;

import java.math.BigDecimal;
import java.util.UUID;

// CAMBIO: se quitó @Repository; el bean es MercadoPagoClient, no esta interfaz.
public interface PasarelaPago {

    /** Crea la orden de cobro y devuelve su id y la URL a la que hay que mandar al comprador. */
    OrdenCreada crearOrden(UUID compraId, CreditPlan plan, String emailComprador);

    /** Le pregunta a la pasarela el estado real de una orden (no se confía en lo que llega en el webhook). */
    OrdenConsultada consultarOrden(String orderId);

    /** Comprueba que el webhook lo mandó de verdad la pasarela (firma del header x-signature). */
    boolean firmaValida(String xSignature, String xRequestId, String dataId);

    record OrdenCreada(String orderId, String checkoutUrl) {}

    record OrdenConsultada(

            String orderId,
            String status,
            String statusDetail,
            BigDecimal totalAmount,
            String externalReference

    ) {
        /** Pago aprobado y acreditado al vendedor (status processed + detail accredited). */
        public boolean estaAprobada() {
            return "processed".equals(status) && "accredited".equals(statusDetail);
        }

        /** Orden cancelada, vencida o fallida sin que se complete el pago. */
        public boolean estaRechazada() {
            return "canceled".equals(status) || "failed".equals(status);
        }
    }

}
