package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record SendOrderResultResource(
    OrderResource order,
    @Schema(description = "PLATFORM o WHATSAPP") String channel,
    @Schema(description = "Enlace de WhatsApp con el pedido escrito; null si va por la plataforma")
        String whatsappUrl,
    String message) {}
