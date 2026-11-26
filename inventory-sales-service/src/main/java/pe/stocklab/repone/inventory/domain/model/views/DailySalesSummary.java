package pe.stocklab.repone.inventory.domain.model.views;

import java.math.BigDecimal;

/** Totals of the sales of one day (US06). */
public record DailySalesSummary(long salesCount, long unitsSold, BigDecimal total) {}
