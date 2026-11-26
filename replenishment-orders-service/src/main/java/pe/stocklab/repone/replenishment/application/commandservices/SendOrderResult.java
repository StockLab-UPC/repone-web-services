package pe.stocklab.repone.replenishment.application.commandservices;

import pe.stocklab.repone.replenishment.domain.model.views.OrderDetails;

/**
 * @param channel PLATFORM when the supplier sees the order in its panel, WHATSAPP otherwise
 * @param whatsappUrl link that opens WhatsApp with the order already written, or null
 */
public record SendOrderResult(
    OrderDetails order, String channel, String whatsappUrl, String message) {

  public static final String PLATFORM = "PLATFORM";
  public static final String WHATSAPP = "WHATSAPP";
}
