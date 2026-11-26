package pe.stocklab.repone.inventory.application.queryservices;

import java.time.ZoneId;

/** The stores are in Peru: business days start and end in Lima time. */
public final class StoreTime {

  public static final ZoneId ZONE = ZoneId.of("America/Lima");

  private StoreTime() {}
}
