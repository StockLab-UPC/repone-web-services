package pe.stocklab.repone.inventory.application.importing;

import java.util.List;

/** Outcome of a catalog import: valid rows are created, the others are reported with the reason. */
public record ImportResult(int processed, int created, List<RowError> errors) {

  public record RowError(int row, String message) {}

  public int failed() {
    return errors.size();
  }
}
