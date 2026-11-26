package pe.stocklab.repone.analytics.infrastructure.persistence.jdbc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.analytics.domain.model.views.ProductSalesSnapshot;
import pe.stocklab.repone.analytics.domain.repositories.RotationRepository;

@Repository
class JdbcRotationRepository implements RotationRepository {

  /**
   * Only products assigned to the supplier, and only in stores that authorized it (QA03). Sales
   * are attributed to the current supplier of the product, so a sale that arrived before the
   * assignment still counts.
   */
  private static final String SUPPLIER_SNAPSHOTS =
      """
      SELECT p.store_id, s.name AS store_name, s.zone, p.product_id, p.sku, p.name AS product_name,
             p.stock, p.reorder_point,
             COALESCE(SUM(r.units_sold), 0) AS units_sold,
             COALESCE(SUM(r.revenue), 0) AS revenue
      FROM products p
      JOIN supplier_stores ss
        ON ss.store_id = p.store_id AND ss.supplier_id = p.supplier_id AND ss.authorized
      LEFT JOIN stores s ON s.store_id = p.store_id
      LEFT JOIN rotation_daily r
        ON r.product_id = p.product_id AND r.business_date BETWEEN ? AND ?
      WHERE p.supplier_id = ?
      GROUP BY p.store_id, s.name, s.zone, p.product_id, p.sku, p.name, p.stock, p.reorder_point
      """;

  private final JdbcTemplate jdbcTemplate;

  JdbcRotationRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public List<ProductSalesSnapshot> findSupplierSnapshots(
      UUID supplierId, LocalDate from, LocalDate to) {
    return jdbcTemplate.query(
        SUPPLIER_SNAPSHOTS,
        (rs, row) ->
            new ProductSalesSnapshot(
                rs.getObject("store_id", UUID.class),
                rs.getString("store_name"),
                rs.getString("zone"),
                rs.getObject("product_id", UUID.class),
                rs.getString("sku"),
                rs.getString("product_name"),
                rs.getObject("stock", Integer.class),
                rs.getObject("reorder_point", Integer.class),
                rs.getInt("units_sold"),
                rs.getBigDecimal("revenue")),
        from,
        to,
        supplierId);
  }
}
