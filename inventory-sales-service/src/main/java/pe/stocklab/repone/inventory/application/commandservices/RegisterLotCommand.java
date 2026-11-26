package pe.stocklab.repone.inventory.application.commandservices;

import java.time.LocalDate;
import java.util.UUID;

public record RegisterLotCommand(UUID storeId, UUID productId, LocalDate expiresOn, int quantity) {}
