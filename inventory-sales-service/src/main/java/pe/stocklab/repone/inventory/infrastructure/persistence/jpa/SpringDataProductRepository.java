package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;

interface SpringDataProductRepository extends JpaRepository<Product, UUID> {

  boolean existsByStoreIdAndSku(UUID storeId, String sku);

  List<Product> findAllByStoreIdAndIdIn(UUID storeId, Collection<UUID> ids);

  Optional<Product> findByStoreIdAndId(UUID storeId, UUID id);

  @Query(
      """
      select new pe.stocklab.repone.inventory.domain.model.views.ProductStockView(
          p.id, p.sku, p.barcode, p.name, p.price, s.quantity, s.reorderPoint, ps.supplierId)
      from Product p join Stock s on s.productId = p.id
      left join ProductSupplier ps on ps.productId = p.id
      where p.storeId = :storeId and p.id = :productId
      """)
  Optional<ProductStockView> findViewByStoreIdAndId(
      @Param("storeId") UUID storeId, @Param("productId") UUID productId);

  @Query(
      value =
          """
          select new pe.stocklab.repone.inventory.domain.model.views.ProductStockView(
              p.id, p.sku, p.barcode, p.name, p.price, s.quantity, s.reorderPoint, ps.supplierId)
          from Product p join Stock s on s.productId = p.id
          left join ProductSupplier ps on ps.productId = p.id
          where p.storeId = :storeId
          order by p.name
          """,
      countQuery = "select count(p) from Product p where p.storeId = :storeId")
  Page<ProductStockView> findAllWithStock(@Param("storeId") UUID storeId, Pageable pageable);

  @Query(
      value =
          """
          select new pe.stocklab.repone.inventory.domain.model.views.ProductStockView(
              p.id, p.sku, p.barcode, p.name, p.price, s.quantity, s.reorderPoint, ps.supplierId)
          from Product p join Stock s on s.productId = p.id
          left join ProductSupplier ps on ps.productId = p.id
          where p.storeId = :storeId
            and (lower(p.name) like :pattern escape '\\' or p.barcode = :term or lower(p.sku) = :sku)
          order by p.name
          """,
      countQuery =
          """
          select count(p) from Product p
          where p.storeId = :storeId
            and (lower(p.name) like :pattern escape '\\' or p.barcode = :term or lower(p.sku) = :sku)
          """)
  Page<ProductStockView> searchWithStock(
      @Param("storeId") UUID storeId,
      @Param("term") String term,
      @Param("sku") String sku,
      @Param("pattern") String pattern,
      Pageable pageable);
}
