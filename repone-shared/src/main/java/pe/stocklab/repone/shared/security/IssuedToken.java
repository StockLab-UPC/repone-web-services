package pe.stocklab.repone.shared.security;

import java.time.Instant;

/** Signed access token and the moment it stops being valid. */
public record IssuedToken(String value, Instant expiresAt) {}
