package pe.stocklab.repone.inventory.interfaces.rest.resources;

import java.util.List;

public record ImportResultResource(
    int processed, int created, int failed, List<RowErrorResource> errors) {

  public record RowErrorResource(int row, String message) {}
}
