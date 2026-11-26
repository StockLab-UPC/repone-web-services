package pe.stocklab.repone.inventory.interfaces.rest.resources;

import java.util.List;

public record ProductPageResource(
    List<ProductResource> content, int page, int size, long totalElements, int totalPages) {}
