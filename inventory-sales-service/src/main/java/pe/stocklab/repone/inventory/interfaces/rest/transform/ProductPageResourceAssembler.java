package pe.stocklab.repone.inventory.interfaces.rest.transform;

import org.springframework.data.domain.Page;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;
import pe.stocklab.repone.inventory.interfaces.rest.resources.ProductPageResource;

public final class ProductPageResourceAssembler {

  private ProductPageResourceAssembler() {}

  public static ProductPageResource toResource(Page<ProductStockView> page) {
    return new ProductPageResource(
        page.getContent().stream().map(ProductResourceAssembler::toResource).toList(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages());
  }
}
