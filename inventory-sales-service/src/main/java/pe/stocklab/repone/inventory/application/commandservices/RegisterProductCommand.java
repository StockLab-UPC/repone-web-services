package pe.stocklab.repone.inventory.application.commandservices;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterProductCommand(
    UUID storeId,
    String sku,
    String barcode,
    String name,
    BigDecimal price,
    int initialStock,
    int reorderPoint) {}
