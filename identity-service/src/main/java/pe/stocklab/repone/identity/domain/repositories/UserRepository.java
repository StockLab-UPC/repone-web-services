package pe.stocklab.repone.identity.domain.repositories;

import java.util.Optional;
import pe.stocklab.repone.identity.domain.model.aggregates.User;

public interface UserRepository {

  Optional<User> findByEmail(String email);
}
