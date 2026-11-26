package pe.stocklab.repone.replenishment.domain.model.views;

import pe.stocklab.repone.replenishment.domain.model.aggregates.Alert;

public record AlertView(Alert alert, String productName) {}
