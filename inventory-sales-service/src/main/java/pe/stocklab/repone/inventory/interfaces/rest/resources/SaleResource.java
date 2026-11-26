package pe.stocklab.repone.inventory.interfaces.rest.resources;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleResource(UUID saleId, UUID clientSaleId, BigDecimal total, String status) {}
