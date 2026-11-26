package pe.stocklab.repone.analytics.domain.model.valueobjects;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Rotation panel of a distributor (US17) for the period [from, to]. */
public record RotationReport(
    UUID supplierId,
    LocalDate from,
    LocalDate to,
    int weeks,
    List<ZoneRotation> zones,
    List<ProductRotation> products,
    List<StoreAtRisk> storesAtRisk) {}
