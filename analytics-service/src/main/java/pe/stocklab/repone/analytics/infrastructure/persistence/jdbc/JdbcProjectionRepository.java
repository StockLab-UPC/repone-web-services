package pe.stocklab.repone.analytics.infrastructure.persistence.jdbc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.analytics.domain.repositories.ProjectionRepository;

/**
 * Upserts of the read model. rotation_daily keeps the zone and supplier known when the sale
 * arrived; they are filled in afterwards when StoreRegistered or ProductSupplierAssigned come late.
 */
@Repository
class JdbcProjectionRepository implements ProjectionRepository {

  private final JdbcTemplate jdbcTemplate;

  JdbcProjectionRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public void saveStore(UUID storeId, String name, String zone) {
    jdbcTemplate.update(
        """
        INSERT INTO stores (store_id, name, zone, updated_at) VALUES (?, ?, ?, now())
        ON CONFLICT (store_id) DO UPDATE
            SET name = EXCLUDED.name, zone = EXCLUDED.zone, updated_at = now()
        """,
        storeId,
        name,
        zone);
    jdbcTemplate.update(
        "UPDATE rotation_daily SET zone = ? WHERE store_id = ? AND zone IS NULL", zone, storeId);
  }

  @Override
  public void saveProduct(
      UUID storeId,
      UUID productId,
      String sku,
      String name,
      UUID supplierId,
      Integer stock,
      Integer reorderPoint) {
    // A StockChanged that arrived first is newer than the stock announced at registration.
    jdbcTemplate.update(
        """
        INSERT INTO products
            (product_id, store_id, sku, name, supplier_id, stock, reorder_point, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, now())
        ON CONFLICT (product_id) DO UPDATE
            SET sku = EXCLUDED.sku,
                name = EXCLUDED.name,
                supplier_id = COALESCE(products.supplier_id, EXCLUDED.supplier_id),
                stock = COALESCE(products.stock, EXCLUDED.stock),
                reorder_point = COALESCE(products.reorder_point, EXCLUDED.reorder_point),
                updated_at = now()
        """,
        productId,
        storeId,
        sku,
        name,
        supplierId,
        stock,
        reorderPoint);
    fillSupplierOfSales(productId);
  }

  @Override
  public void assignSupplier(UUID storeId, UUID productId, UUID supplierId) {
    jdbcTemplate.update(
        """
        INSERT INTO products (product_id, store_id, supplier_id, updated_at) VALUES (?, ?, ?, now())
        ON CONFLICT (product_id) DO UPDATE
            SET supplier_id = EXCLUDED.supplier_id, updated_at = now()
        """,
        productId,
        storeId,
        supplierId);
    fillSupplierOfSales(productId);
  }

  /** The history of a product is shown under its current supplier. */
  private void fillSupplierOfSales(UUID productId) {
    jdbcTemplate.update(
        """
        UPDATE rotation_daily r SET supplier_id = p.supplier_id
        FROM products p
        WHERE p.product_id = ? AND r.product_id = p.product_id AND p.supplier_id IS NOT NULL
        """,
        productId);
  }

  @Override
  public void saveStock(UUID storeId, UUID productId, int quantity, int reorderPoint) {
    jdbcTemplate.update(
        """
        INSERT INTO products (product_id, store_id, stock, reorder_point, updated_at)
        VALUES (?, ?, ?, ?, now())
        ON CONFLICT (product_id) DO UPDATE
            SET stock = EXCLUDED.stock, reorder_point = EXCLUDED.reorder_point, updated_at = now()
        """,
        productId,
        storeId,
        quantity,
        reorderPoint);
  }

  @Override
  public void saveSupplierStore(UUID supplierId, UUID storeId, boolean authorized) {
    jdbcTemplate.update(
        """
        INSERT INTO supplier_stores (supplier_id, store_id, authorized, updated_at)
        VALUES (?, ?, ?, now())
        ON CONFLICT (supplier_id, store_id) DO UPDATE
            SET authorized = EXCLUDED.authorized, updated_at = now()
        """,
        supplierId,
        storeId,
        authorized);
  }

  @Override
  public void addSale(
      UUID storeId, UUID productId, LocalDate businessDate, int units, BigDecimal revenue) {
    jdbcTemplate.update(
        """
        INSERT INTO rotation_daily
            (store_id, product_id, business_date, zone, supplier_id, units_sold, revenue)
        VALUES (?, ?, ?,
                (SELECT zone FROM stores WHERE store_id = ?),
                (SELECT supplier_id FROM products WHERE product_id = ?),
                ?, ?)
        ON CONFLICT (store_id, product_id, business_date) DO UPDATE
            SET units_sold = rotation_daily.units_sold + EXCLUDED.units_sold,
                revenue = rotation_daily.revenue + EXCLUDED.revenue
        """,
        storeId,
        productId,
        businessDate,
        storeId,
        productId,
        units,
        revenue);
  }
}
