package pe.stocklab.repone.supplier.domain.model.valueobjects;

import java.util.List;

/** Lines of a purchase request, stored as one JSON document in the payload column. */
public record PurchaseRequestLines(List<PurchaseRequestLine> lines) {

  public PurchaseRequestLines {
    lines = lines == null ? List.of() : List.copyOf(lines);
  }
}
