package pe.stocklab.repone.identity.domain.services;

/** Port to compare a raw password with the stored hash without exposing the algorithm. */
public interface PasswordHasher {

  boolean matches(String rawPassword, String passwordHash);
}
