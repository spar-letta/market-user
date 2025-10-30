package auth.repository;

import auth.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByNameIgnoreCase(String name);

    @Query("select r from Role r where r.deleted = false")
    List<Role> findAllAndDeletedIsFalse();

    Optional<Role> findByPublicIdAndDeletedIsFalse(UUID rolePublicId);

    @Query("SELECT r FROM Role r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :searchParam, '%')) AND r.deleted = false")
    Page<Role> findByNameIgnoreCaseAndDeletedFalse(@Param("searchParam") String searchParam, Pageable pageable);
}