package pe.stocklab.repone.inventory.interfaces.rest.resources;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesSummaryResource(
    LocalDate date, long salesCount, long unitsSold, BigDecimal total) {}
