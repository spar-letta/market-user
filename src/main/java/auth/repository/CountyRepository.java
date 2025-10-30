package auth.repository;

import auth.entity.County;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CountyRepository extends JpaRepository<County, Long> {
    Optional<County> findByNameIgnoreCaseAndDeletedIsFalse(String name);

    Optional<County> findByPublicId(UUID uuid);
}
