package pe.stocklab.repone.inventory.application.commandservices;

import pe.stocklab.repone.shared.error.ResourceNotFoundException;

/** Errors shared by the services that work on a single product of the store. */
final class ProductLookups {

  private ProductLookups() {}

  /** Products of another store are reported as missing, like any other resource (ADR02). */
  static ResourceNotFoundException productNotFound() {
    return new ResourceNotFoundException(
        "PRODUCT_NOT_FOUND", "El producto no existe en su local");
  }
}
