package pe.stocklab.repone.identity.interfaces.rest.resources;

import java.util.UUID;

public record UserResource(UUID id, String email, String fullName) {}
