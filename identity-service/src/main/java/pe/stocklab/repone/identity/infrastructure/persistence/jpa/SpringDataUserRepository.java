package pe.stocklab.repone.identity.infrastructure.persistence.jpa;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.identity.domain.model.aggregates.User;

interface SpringDataUserRepository extends JpaRepository<User, UUID> {

  Optional<User> findByEmail(String email);
}
