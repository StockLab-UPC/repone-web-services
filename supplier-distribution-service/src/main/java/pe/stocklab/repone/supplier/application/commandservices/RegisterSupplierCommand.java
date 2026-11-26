package pe.stocklab.repone.supplier.application.commandservices;

import java.util.UUID;

/**
 * @param platformSupplierId set to link a distributor registered on the platform; when null a
 *     supplier of the store is created with the name, contact and phone
 */
public record RegisterSupplierCommand(
    UUID storeId, String name, String contact, String phone, UUID platformSupplierId) {}
