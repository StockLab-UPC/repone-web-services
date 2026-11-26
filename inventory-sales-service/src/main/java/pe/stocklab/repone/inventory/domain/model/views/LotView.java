package pe.stocklab.repone.inventory.domain.model.views;

import java.time.LocalDate;
import java.util.UUID;

/** Lot with the name of its product, for the list of products about to expire (US11). */
public record LotView(
    UUID lotId, UUID productId, String productName, LocalDate expiresOn, int remainingQuantity) {}
