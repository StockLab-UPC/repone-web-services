package pe.stocklab.repone.supplier.interfaces.rest.resources;

import java.util.UUID;

public record SupplierResource(
    UUID id, String name, String contact, String phone, boolean registered, boolean authorized) {}
