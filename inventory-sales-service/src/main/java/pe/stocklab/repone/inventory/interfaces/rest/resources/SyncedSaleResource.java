package pe.stocklab.repone.inventory.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SyncedSaleResource(
    UUID clientSaleId, UUID saleId, String status, BigDecimal total, String code, String message) {}
