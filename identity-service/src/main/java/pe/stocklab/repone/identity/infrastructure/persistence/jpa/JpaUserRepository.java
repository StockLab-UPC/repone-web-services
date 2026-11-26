package pe.stocklab.repone.identity.infrastructure.persistence.jpa;

import java.util.Optional;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.identity.domain.model.aggregates.User;
import pe.stocklab.repone.identity.domain.repositories.UserRepository;

@Repository
class JpaUserRepository implements UserRepository {

  private final SpringDataUserRepository repository;

  JpaUserRepository(SpringDataUserRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<User> findByEmail(String email) {
    return repository.findByEmail(email);
  }
}
