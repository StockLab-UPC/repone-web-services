package pe.stocklab.repone.supplier.interfaces.rest.resources;

import java.util.UUID;

public record SupplierProfileResource(
    UUID id, String name, String contact, String phone, boolean registered) {}
