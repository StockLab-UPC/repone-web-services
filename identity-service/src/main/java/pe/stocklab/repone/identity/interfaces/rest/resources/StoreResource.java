package pe.stocklab.repone.identity.interfaces.rest.resources;

import java.util.UUID;

public record StoreResource(UUID id, String name, String zone, String role) {}
