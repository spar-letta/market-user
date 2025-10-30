package auth.repository;

import auth.entity.County;
import auth.entity.SubCounty;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SubCountyRepository extends JpaRepository<SubCounty, Long> {
    Optional<SubCounty> findByNameIgnoreCaseAndCountyAndDeletedIsFalse(String name, County savedCounty);

    Optional<SubCounty> findByPublicIdAndCounty(@NotNull UUID uuid, County county);

    Page<SubCounty> findByCounty(County county, Pageable pageable);
}
