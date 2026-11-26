package pe.stocklab.repone.supplier.application.queryservices;

import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;

/** A purchase request with the name and zone of the store that sent it, when already known. */
public record PurchaseRequestDetails(PurchaseRequest request, String storeName, String zone) {}
