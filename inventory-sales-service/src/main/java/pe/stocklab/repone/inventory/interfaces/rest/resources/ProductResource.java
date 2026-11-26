package pe.stocklab.repone.inventory.interfaces.rest.resources;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResource(
    UUID id,
    String sku,
    String barcode,
    String name,
    BigDecimal price,
    int quantity,
    int reorderPoint,
    boolean lowStock,
    UUID supplierId) {}
