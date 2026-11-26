package pe.stocklab.repone.supplier.interfaces.rest.resources;

import java.time.Instant;
import java.util.UUID;

public record PortfolioStoreResource(
    UUID storeId, String name, String zone, Instant authorizedAt) {}
