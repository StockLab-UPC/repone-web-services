package pe.stocklab.repone.inventory.interfaces.rest.resources;

import java.util.List;

public record SyncSalesResultResource(
    int synced, int conflicts, int rejected, List<SyncedSaleResource> results) {}
