package pe.stocklab.repone.inventory.application.importing;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import pe.stocklab.repone.inventory.application.commandservices.RegisterProductCommand;
import pe.stocklab.repone.inventory.application.commandservices.RegisterProductCommandService;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;
import pe.stocklab.repone.shared.error.ApiException;

/**
 * US01: loads the initial catalog from a file. Each row is registered in its own transaction with
 * the same rules as US02, so a wrong row does not stop the others and is reported with its reason.
 */
@Service
public class ImportProductsCommandService {

  static final int MAX_ROWS = 2_000;

  private final ProductRowReader rowReader;
  private final RegisterProductCommandService registerProductCommandService;

  public ImportProductsCommandService(
      ProductRowReader rowReader, RegisterProductCommandService registerProductCommandService) {
    this.rowReader = rowReader;
    this.registerProductCommandService = registerProductCommandService;
  }

  public ImportResult handle(UUID storeId, String fileName, InputStream content) {
    List<ProductRow> rows =
        rowReader.read(fileName, content).stream().filter(row -> !row.isBlank()).toList();
    if (rows.isEmpty()) {
      throw new InvalidCatalogFileException("El archivo no tiene productos");
    }
    if (rows.size() > MAX_ROWS) {
      throw new InvalidCatalogFileException(
          "El archivo tiene %d productos; el máximo por carga es %d"
              .formatted(rows.size(), MAX_ROWS));
    }
    int created = 0;
    List<ImportResult.RowError> errors = new ArrayList<>();
    for (ProductRow row : rows) {
      try {
        registerProductCommandService.handle(toCommand(storeId, row));
        created++;
      } catch (ApiException | DomainRuleViolationException e) {
        errors.add(new ImportResult.RowError(row.rowNumber(), e.getMessage()));
      }
    }
    return new ImportResult(rows.size(), created, errors);
  }

  private static RegisterProductCommand toCommand(UUID storeId, ProductRow row) {
    return new RegisterProductCommand(
        storeId,
        row.sku(),
        row.barcode(),
        row.name(),
        decimal(row.price(), "El precio"),
        wholeNumber(row.initialStock(), "El stock inicial"),
        wholeNumber(row.reorderPoint(), "El punto de reorden"));
  }

  private static BigDecimal decimal(String value, String field) {
    if (value == null || value.isBlank()) {
      throw new DomainRuleViolationException(field + " es obligatorio");
    }
    try {
      return new BigDecimal(value.trim().replace("S/", "").replace(',', '.').trim());
    } catch (NumberFormatException e) {
      throw new DomainRuleViolationException(field + " no es un número: " + value.trim());
    }
  }

  private static int wholeNumber(String value, String field) {
    BigDecimal number = decimal(value, field);
    try {
      return number.intValueExact();
    } catch (ArithmeticException e) {
      throw new DomainRuleViolationException(field + " debe ser un número entero");
    }
  }
}
