package pe.stocklab.repone.inventory.application.importing;

import java.io.InputStream;
import java.util.List;

/** Port that reads the rows of a catalog file (Excel or CSV) uploaded by the store (US01). */
public interface ProductRowReader {

  /**
   * @throws InvalidCatalogFileException when the file cannot be read or lacks a required column
   */
  List<ProductRow> read(String fileName, InputStream content);
}
