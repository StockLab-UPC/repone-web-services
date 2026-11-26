package pe.stocklab.repone.supplier.domain.model.views;

import java.util.UUID;

/** Supplier as seen by one store, with the state of its link. */
public record LinkedSupplierView(
    UUID id, String name, String contact, String phone, boolean registered, boolean authorized) {}
