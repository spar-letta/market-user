package auth.service;

import auth.dto.request.*;
import auth.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.UUID;

public interface UserService {

    User createUser(CreateUserDTO createUserDTO);

    User getUserByPublicId(UUID publicId);

    User updateUser(CreateUserDTO createUserDTO, UUID publicId);

    Page<User> getUsers(String roleName, Pageable pageable);

    User getUserProfile();

    User updateUserProfile(UserProfileDto userProfileDto);

    User assignRoleToUser(RoleDto request, UUID publicId);

    User getOneUser(String username);

    User getOneUserByPublicId(UUID uuid);

    User createCountyUser(@Valid CreateCountyUserDTO createCountyUserDTO) throws Exception;

    Map<String, String> checkUserName(String username);

    void deleteUser(UUID publicId, Authentication loggedInUser);

    Map<String, Boolean> validateUserRole(String roleName, UUID userPublicId);
}
