package auth.repository;

import auth.dto.datatypes.TypeOfUser;
import auth.entity.Role;
import auth.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPublicId(UUID publicId);

    Optional<User> findByUserNameIgnoreCaseAndTypeOfUser(String userName, TypeOfUser typeOfUser);

    Optional<User> findByUserNameIgnoreCase(String userName);

    boolean existsByContactEmail(String email);

    @Query("select u from User u where ?1 member of u.roles")
    Page<User> findByRoles(Role role, Pageable pageable);


    @Query("select u from User u join u.roles r where replace(upper(r.name), ' ', '') = replace(upper(upper(?1)), ' ', '') and u.publicId" +
            " = ?2")
    User findByRolesAndUserId(String roleName, UUID userPublicId);
}
