package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.replenishment.domain.model.entities.RecommendationSnapshot;

interface SpringDataRecommendationSnapshotRepository
    extends JpaRepository<RecommendationSnapshot, UUID> {}
