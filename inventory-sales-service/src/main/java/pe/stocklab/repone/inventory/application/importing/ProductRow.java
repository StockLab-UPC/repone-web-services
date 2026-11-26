package pe.stocklab.repone.inventory.application.importing;

/**
 * One row of a catalog file as text, before validation.
 *
 * @param rowNumber number of the row in the file (the header is row 1)
 */
public record ProductRow(
    int rowNumber,
    String name,
    String sku,
    String barcode,
    String price,
    String initialStock,
    String reorderPoint) {

  public boolean isBlank() {
    return isEmpty(name)
        && isEmpty(sku)
        && isEmpty(barcode)
        && isEmpty(price)
        && isEmpty(initialStock)
        && isEmpty(reorderPoint);
  }

  private static boolean isEmpty(String value) {
    return value == null || value.isBlank();
  }
}
