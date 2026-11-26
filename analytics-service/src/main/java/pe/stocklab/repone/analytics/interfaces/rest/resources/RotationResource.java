package pe.stocklab.repone.analytics.interfaces.rest.resources;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RotationResource(
    UUID supplierId,
    LocalDate from,
    LocalDate to,
    int weeks,
    List<ZoneRotationResource> zones,
    List<ProductRotationResource> products,
    List<StoreAtRiskResource> storesAtRisk) {}
