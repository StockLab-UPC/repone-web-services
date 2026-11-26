package pe.stocklab.repone.supplier.interfaces.rest.transform;

import pe.stocklab.repone.supplier.application.queryservices.PurchaseRequestDetails;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.interfaces.rest.resources.PurchaseRequestLineResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.PurchaseRequestResource;

public final class PurchaseRequestResourceAssembler {

  private PurchaseRequestResourceAssembler() {}

  public static PurchaseRequestResource toResource(PurchaseRequestDetails details) {
    PurchaseRequest request = details.request();
    return new PurchaseRequestResource(
        request.getOrderId(),
        request.getStoreId(),
        details.storeName(),
        details.zone(),
        request.getStatus().name(),
        request.getIssuedAt(),
        request.getAcceptedAt(),
        request.getTotal(),
        request.getLines().stream()
            .map(
                line ->
                    new PurchaseRequestLineResource(
                        line.lineNo(),
                        line.productId(),
                        line.productName(),
                        line.sku(),
                        line.quantity(),
                        line.priceSnapshot()))
            .toList());
  }
}
