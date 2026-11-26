package pe.stocklab.repone.inventory.infrastructure.importing;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.inventory.application.importing.InvalidCatalogFileException;
import pe.stocklab.repone.inventory.application.importing.ProductRow;
import pe.stocklab.repone.inventory.application.importing.ProductRowReader;

/**
 * Reads the first sheet of an .xlsx file, or a .csv separated by commas or semicolons. The first
 * row holds the column names; Spanish and English names are accepted and accents are ignored.
 */
@Component
class SpreadsheetProductRowReader implements ProductRowReader {

  private static final Map<String, String> COLUMNS =
      Map.ofEntries(
          Map.entry("nombre", "name"),
          Map.entry("name", "name"),
          Map.entry("producto", "name"),
          Map.entry("sku", "sku"),
          Map.entry("codigo", "sku"),
          Map.entry("codigo_barras", "barcode"),
          Map.entry("codigo_de_barras", "barcode"),
          Map.entry("barcode", "barcode"),
          Map.entry("precio", "price"),
          Map.entry("precio_venta", "price"),
          Map.entry("price", "price"),
          Map.entry("stock_inicial", "initialStock"),
          Map.entry("stock", "initialStock"),
          Map.entry("initial_stock", "initialStock"),
          Map.entry("punto_reorden", "reorderPoint"),
          Map.entry("punto_de_reorden", "reorderPoint"),
          Map.entry("reorder_point", "reorderPoint"));
  private static final List<String> REQUIRED =
      List.of("name", "sku", "price", "initialStock", "reorderPoint");

  @Override
  public List<ProductRow> read(String fileName, InputStream content) {
    String lower = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
    try {
      if (lower.endsWith(".csv")) {
        return readCsv(content);
      }
      if (lower.endsWith(".xlsx") || lower.endsWith(".xls")) {
        return readWorkbook(content);
      }
    } catch (IOException | RuntimeException e) {
      if (e instanceof InvalidCatalogFileException invalid) {
        throw invalid;
      }
      throw new InvalidCatalogFileException(
          "No pudimos leer el archivo. Revise que no esté dañado");
    }
    throw new InvalidCatalogFileException("Suba un archivo de Excel (.xlsx) o CSV (.csv)");
  }

  private static List<ProductRow> readWorkbook(InputStream content) throws IOException {
    try (Workbook workbook = WorkbookFactory.create(content)) {
      Sheet sheet = workbook.getSheetAt(0);
      DataFormatter formatter = new DataFormatter(Locale.ROOT);
      List<List<String>> table = new ArrayList<>();
      for (int index = 0; index <= sheet.getLastRowNum(); index++) {
        Row row = sheet.getRow(index);
        List<String> cells = new ArrayList<>();
        if (row != null) {
          for (int column = 0; column < Math.max(row.getLastCellNum(), 0); column++) {
            Cell cell = row.getCell(column);
            cells.add(cell == null ? "" : formatter.formatCellValue(cell).trim());
          }
        }
        table.add(cells);
      }
      return toRows(table);
    }
  }

  private static List<ProductRow> readCsv(InputStream content) throws IOException {
    BufferedReader reader =
        new BufferedReader(new InputStreamReader(content, StandardCharsets.UTF_8));
    List<String> lines = reader.lines().toList();
    if (lines.isEmpty()) {
      return List.of();
    }
    String header = lines.getFirst().replace("﻿", "");
    long semicolons = header.chars().filter(c -> c == ';').count();
    long commas = header.chars().filter(c -> c == ',').count();
    char separator = semicolons > commas ? ';' : ',';
    List<List<String>> table = new ArrayList<>();
    table.add(splitCsv(header, separator));
    lines.stream().skip(1).forEach(line -> table.add(splitCsv(line, separator)));
    return toRows(table);
  }

  private static List<String> splitCsv(String line, char separator) {
    List<String> cells = new ArrayList<>();
    StringBuilder current = new StringBuilder();
    boolean quoted = false;
    for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if (c == '"') {
        if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
          current.append('"');
          i++;
        } else {
          quoted = !quoted;
        }
      } else if (c == separator && !quoted) {
        cells.add(current.toString().trim());
        current.setLength(0);
      } else {
        current.append(c);
      }
    }
    cells.add(current.toString().trim());
    return cells;
  }

  private static List<ProductRow> toRows(List<List<String>> table) {
    if (table.isEmpty()) {
      return List.of();
    }
    Map<String, Integer> positions = new HashMap<>();
    List<String> header = table.getFirst();
    for (int column = 0; column < header.size(); column++) {
      String field = COLUMNS.get(normalize(header.get(column)));
      if (field != null) {
        positions.putIfAbsent(field, column);
      }
    }
    List<String> missing =
        REQUIRED.stream().filter(field -> !positions.containsKey(field)).toList();
    if (!missing.isEmpty()) {
      throw new InvalidCatalogFileException(
          "Faltan columnas en la primera fila. Use: nombre, sku, codigo_barras, precio,"
              + " stock_inicial, punto_reorden");
    }
    List<ProductRow> rows = new ArrayList<>();
    for (int index = 1; index < table.size(); index++) {
      List<String> cells = table.get(index);
      rows.add(
          new ProductRow(
              index + 1,
              cell(cells, positions.get("name")),
              cell(cells, positions.get("sku")),
              cell(cells, positions.get("barcode")),
              cell(cells, positions.get("price")),
              cell(cells, positions.get("initialStock")),
              cell(cells, positions.get("reorderPoint"))));
    }
    return rows;
  }

  private static String cell(List<String> cells, Integer position) {
    return position == null || position >= cells.size() ? null : cells.get(position);
  }

  private static String normalize(String header) {
    String withoutAccents =
        Normalizer.normalize(header.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
    return withoutAccents.replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
  }
}
