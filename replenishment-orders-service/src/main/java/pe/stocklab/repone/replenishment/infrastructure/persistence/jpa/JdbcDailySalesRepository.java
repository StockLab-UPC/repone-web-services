package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.repositories.DailySalesRepository;

/** Daily totals are upserted with SQL, so several sales of the same day add up in one row. */
@Repository
class JdbcDailySalesRepository implements DailySalesRepository {

  private static final String ADD_UNITS =
      "INSERT INTO daily_sales (store_id, product_id, business_date, units) VALUES (?, ?, ?, ?)"
          + " ON CONFLICT (store_id, product_id, business_date)"
          + " DO UPDATE SET units = daily_sales.units + EXCLUDED.units";
  private static final String UNITS_BY_PRODUCT =
      "SELECT product_id, SUM(units) AS units FROM daily_sales"
          + " WHERE store_id = ? AND business_date >= ? AND business_date < ?"
          + " GROUP BY product_id";

  private final JdbcTemplate jdbcTemplate;

  JdbcDailySalesRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public void addUnits(UUID storeId, UUID productId, LocalDate businessDate, int units) {
    jdbcTemplate.update(ADD_UNITS, storeId, productId, businessDate, units);
  }

  @Override
  public Map<UUID, Integer> unitsByProduct(UUID storeId, LocalDate from, LocalDate to) {
    Map<UUID, Integer> units = new HashMap<>();
    jdbcTemplate.query(
        UNITS_BY_PRODUCT,
        rs -> {
          units.put(rs.getObject("product_id", UUID.class), rs.getInt("units"));
        },
        storeId,
        from,
        to);
    return units;
  }
}
