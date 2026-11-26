package pe.stocklab.repone.supplier.domain.model.views;

import java.time.Instant;
import java.util.UUID;

/** Store that authorized a supplier. Name and zone are null until Identity announces the store. */
public record PortfolioStoreView(UUID storeId, String name, String zone, Instant authorizedAt) {}
