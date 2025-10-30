package auth.service;

import auth.application.exception.ApplicationOperationException;
import auth.dto.datatypes.EntityTypeDepartment;
import auth.dto.datatypes.TypeOfUser;
import auth.dto.datatypes.UserStatus;
import auth.dto.events.UserCreatedEventDto;
import auth.dto.request.CreateCountyUserDTO;
import auth.dto.request.CreateUserDTO;
import auth.dto.request.RoleDto;
import auth.dto.request.UserProfileDto;
import auth.entity.County;
import auth.entity.Role;
import auth.entity.SubCounty;
import auth.entity.User;
import auth.repository.*;
import auth.utils.events.EventConfig;
import auth.utils.messages.MessageHelper;
import auth.utils.runner.BaseFile;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    @PersistenceContext
    private EntityManager entityManager;

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final PrincipleService principleService;
    private final RabbitTemplate rabbitTemplate;
    private final CountyRepository countyRepository;
    private final SubCountyRepository subCountyRepository;
    private final BaseFile baseFile;
    private final MessageHelper messageHelper;

    @Override
    public User createUser(CreateUserDTO createUserDTO) {
        if (createUserDTO.getTypeOfUser() == TypeOfUser.INTERNAL) {
            return createPrivateUser(createUserDTO);
        } else if (createUserDTO.getTypeOfUser() == TypeOfUser.PUBLIC_NORMAL) {
            return createPublicNormalUser(createUserDTO);
        } else if (createUserDTO.getTypeOfUser() == TypeOfUser.PUBLIC_AUDITOR) {
            return createPublicAuditorUser(createUserDTO);
        } else {
            return null;
        }

    }

    private User createPublicAuditorUser(CreateUserDTO createUserDTO) {
        var optionalUser = userRepository.findByUserNameIgnoreCase(createUserDTO.getUserName());

        if (optionalUser.isPresent()) {
            return optionalUser.get();
        }
        if (ObjectUtils.isEmpty(createUserDTO.getContactEmail()) && ObjectUtils.isEmpty(createUserDTO.getContactPhoneNumber())) {
            throw new ApplicationOperationException("User missing at least one contact info");
        }

        if (createUserDTO.getUserName().contains(" ")) {
            throw new ApplicationOperationException("remove white spaces from username");
        }

        String clearPassword = createUserDTO.getPassword();

        var user = User.builder()
                .userName(createUserDTO.getUserName())
                .firstName(createUserDTO.getFirstName())
                .lastName(createUserDTO.getLastName())
                .otherName(createUserDTO.getOtherName())
                .contactEmail(createUserDTO.getContactEmail())
                .contactPhonenumber(createUserDTO.getContactPhoneNumber())
                .verifiedEmail(false)
                .verifiedPhonenumber(false)
                .status(UserStatus.Active)
                .password(passwordEncoder.encode(clearPassword))
                .clearPassword(clearPassword)
                .changePassword(true)
                .userCodeNumber(UUID.randomUUID())
                .userNationalId(createUserDTO.getUserNationalId())
                .build();

        User savedUser = userRepository.save(user);
        assignRoleToUser(new RoleDto("ROLE_USER_PUBLIC_AUDITOR"), savedUser.getPublicId());

        messageHelper.convertAuditEventDto(EntityTypeDepartment.PUBLIC_AUDITOR_USER_CREATED,
                savedUser.getStatus().name().toLowerCase(),
                savedUser.getFullName(),
                "user auditor created.",
                user.getFullName(),
                user.getPublicId().toString());

        messageHelper.convertAndSendPasswordMessageDto(savedUser.getUsername(), savedUser.getClearPassword(), savedUser.getContactEmail(), savedUser.getFirstName());
        return savedUser;
    }

    private User createPublicNormalUser(CreateUserDTO createUserDTO) {
        var optionalUser = userRepository.findByUserNameIgnoreCase(createUserDTO.getUserName());

        if (createUserDTO.getPassword() == null) {
            throw new ApplicationOperationException("Missing password");
        }

        if (createUserDTO.getUserName() == null) {
            throw new ApplicationOperationException("Missing user name");
        }

        if (optionalUser.isPresent()) {
            return optionalUser.get();
        }

        if (ObjectUtils.isEmpty(createUserDTO.getContactEmail()) && ObjectUtils.isEmpty(createUserDTO.getContactPhoneNumber())) {
            throw new ApplicationOperationException("User missing at least one contact info");
        }

        if (createUserDTO.getUserName().contains(" ")) {
            throw new ApplicationOperationException("remove white spaces from username");
        }


        String clearPassword = createUserDTO.getPassword();

        var user = User.builder()
                .userName(createUserDTO.getUserName())
                .firstName(createUserDTO.getFirstName())
                .lastName(createUserDTO.getLastName())
                .otherName(createUserDTO.getOtherName())
                .contactEmail(createUserDTO.getContactEmail())
                .contactPhonenumber(createUserDTO.getContactPhoneNumber())
                .verifiedEmail(false)
                .verifiedPhonenumber(false)
                .status(UserStatus.Active)
                .password(passwordEncoder.encode(clearPassword))
                .clearPassword(clearPassword)
                .changePassword(true)
                .userCodeNumber(UUID.randomUUID())
                .userNationalId(createUserDTO.getUserNationalId())
                .build();

        User savedUser = userRepository.save(user);
        assignRoleToUser(new RoleDto("ROLE_USER_PUBLIC"), savedUser.getPublicId());

        messageHelper.convertAuditEventDto(EntityTypeDepartment.PUBLIC_USER_CREATED,
                savedUser.getStatus().name().toLowerCase(),
                savedUser.getFullName(),
                "Public user created.",
                user.getFullName(),
                user.getPublicId().toString());

        messageHelper.convertAndSendPasswordMessageDto(savedUser.getUsername(), savedUser.getClearPassword(), savedUser.getContactEmail(), savedUser.getFirstName());

        return savedUser;
    }

    private User createPrivateUser(CreateUserDTO createUserDTO) {
        var optionalUser = userRepository.findByUserNameIgnoreCase(createUserDTO.getContactEmail());
        if (optionalUser.isPresent()) {
            return optionalUser.get();
        }

        if (ObjectUtils.isEmpty(createUserDTO.getContactPhoneNumber())) {
            throw new ApplicationOperationException("User missing contact phone");
        }

        String clearPassword = createUserDTO.getUserNationalId();

        var user = User.builder()
                .userName(createUserDTO.getContactEmail())
                .firstName(createUserDTO.getFirstName())
                .lastName(createUserDTO.getLastName())
                .otherName(createUserDTO.getOtherName())
                .contactEmail(createUserDTO.getContactEmail())
                .contactPhonenumber(createUserDTO.getContactPhoneNumber())
                .verifiedEmail(false)
                .verifiedPhonenumber(false)
                .status(UserStatus.Active)
                .password(passwordEncoder.encode(clearPassword))
                .clearPassword(clearPassword)
                .changePassword(true)
                .userNationalId(createUserDTO.getUserNationalId())
                .typeOfUser(TypeOfUser.INTERNAL)
                .build();

        User savedUser = userRepository.save(user);

        messageHelper.convertAuditEventDto(EntityTypeDepartment.INTERNAL_USER_CREATED,
                savedUser.getStatus().name().toLowerCase(),
                savedUser.getFullName(),
                "Internal user created.",
                user.getFullName(),
                user.getPublicId().toString());

        messageHelper.convertAndSendPasswordMessageDto(savedUser.getUsername(), savedUser.getClearPassword(), savedUser.getContactEmail(), savedUser.getFirstName());

        return savedUser;
    }

    public String generateCommonLangPassword() {
        String upperCaseLetters = RandomStringUtils.random(2, 65, 90, true, true);
        String lowerCaseLetters = RandomStringUtils.random(3, 97, 122, true, true);
        String numbers = RandomStringUtils.randomNumeric(2);
        String specialChar = RandomStringUtils.random(2, 33, 47, false, false);
        String totalChars = RandomStringUtils.randomAlphanumeric(2);
        String combinedChars = upperCaseLetters.concat(lowerCaseLetters)
                .concat(numbers)
                .concat(specialChar)
                .concat(totalChars);
        List<Character> pwdChars = combinedChars.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.toList());
        Collections.shuffle(pwdChars);
        return pwdChars.stream()
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();
    }

    @Override
    public User getUserByPublicId(UUID publicId) {
        return userRepository.findByPublicId(publicId).orElseThrow(() ->
                new ApplicationOperationException("User not found with publicId:" + publicId));
    }

    @Override
    public User updateUser(CreateUserDTO createUserDTO, UUID publicId) {
        var user = userRepository.findByPublicId(publicId).orElseThrow(() ->
                new ApplicationOperationException("User not found with publicId:" + publicId));

        if (ObjectUtils.isEmpty(createUserDTO.getContactEmail()) && ObjectUtils.isEmpty(createUserDTO.getContactPhoneNumber())) {
            throw new ApplicationOperationException("User missing at least one contact info");
        }

        user.setUserName(createUserDTO.getUserName());
        user.setFirstName(createUserDTO.getFirstName());
        user.setLastName(createUserDTO.getLastName());
        user.setOtherName(createUserDTO.getOtherName());
        user.setContactEmail(createUserDTO.getContactEmail());
        user.setContactPhonenumber(createUserDTO.getContactPhoneNumber());

        return userRepository.save(user);
    }

    @Override
    public Page<User> getUsers(String roleName, Pageable pageable) {
        if (roleName != null) {
            Role role = roleRepository.findByNameIgnoreCase(roleName).orElse(null);
            log.info("--------role {}", role.getName());
            return userRepository.findByRoles(role, pageable);
        }
        return userRepository.findAll(pageable);
    }


    @Override
    public User getUserProfile() {
        return principleService.getLoggedInUser();
    }

    @Override
    public User updateUserProfile(UserProfileDto userProfileDto) {
        User user = principleService.getLoggedInUser();
        if (ObjectUtils.isEmpty(userProfileDto.getContactEmail()) && ObjectUtils.isEmpty(userProfileDto.getContactPhonenumber())) {
            throw new ApplicationOperationException("User missing at least one contact info");
        }
        user.setFirstName(userProfileDto.getFirstName());
        user.setLastName(userProfileDto.getLastName());
        user.setOtherName(userProfileDto.getOtherName());
        if (user.isVerifiedEmail()) {
            user.setVerifiedEmail(ObjectUtils.nullSafeEquals(user.getContactEmail(), userProfileDto.getContactEmail()));
        }
        if (user.isVerifiedPhonenumber()) {
            user.setVerifiedPhonenumber(ObjectUtils.nullSafeEquals(user.getContactPhonenumber(), userProfileDto.getContactPhonenumber()));
        }
        user.setContactEmail(userProfileDto.getContactEmail());
        user.setContactPhonenumber(userProfileDto.getContactPhonenumber());

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User assignRoleToUser(RoleDto request, UUID publicId) {
        Optional<Role> optionalRole = roleRepository.findByNameIgnoreCase(request.getName());
        Optional<User> optionalUser = userRepository.findByPublicId(publicId);

        if (optionalRole.isPresent() && optionalUser.isPresent()) {
            Role role = optionalRole.get();
            User user = optionalUser.get();

            if (!user.getRoles().contains(role)) {
                user.getRoles().add(role);
                userRepository.save(user);
            }

            return user;
        }

        return null;
    }


    @Override
    public User getOneUser(String username) {
        if (username != null) {
            Optional<User> optionalUser = userRepository.findByUserNameIgnoreCase(username);
            if (optionalUser.isPresent()) {
                return optionalUser.get();
            }
        }
        return null;
    }

    @Override
    public User getOneUserByPublicId(UUID publicId) {
        return userRepository.findByPublicId(publicId).orElse(null);
    }

    @Override
    public User createCountyUser(CreateCountyUserDTO createCountyUserDTO) throws Exception {
        County county = countyRepository.findByPublicId(createCountyUserDTO.countyPublicId()).orElse(null);
        if (county == null) {
            throw new ApplicationOperationException("County not found");
        }

        if (createCountyUserDTO.typeOfUser() == TypeOfUser.COUNTY_COOPERATIVE_OFFICER) {
            return createCountyOfficer(createCountyUserDTO, county, null);
        }

        if (createCountyUserDTO.typeOfUser() == TypeOfUser.SUB_COUNTY_COOPERATIVE_OFFICER) {
            SubCounty subCounty1 = subCountyRepository.findByPublicIdAndCounty(createCountyUserDTO.subCountyPublicId(), county).orElse(null);
            if (subCounty1 == null) {
                throw new ApplicationOperationException("sub county not found");
            }
            return createCountyOfficer(createCountyUserDTO, county, subCounty1);
        }


        return null;
    }

    @Override
    public Map<String, String> checkUserName(String username) {
        Map<String, String> result = new HashMap<>();
        boolean isAvailable = userRepository.findByUserNameIgnoreCase(username).isEmpty();
        result.put("available", isAvailable ? "available" : "not available");
        return result;
    }

    @Override
    public void deleteUser(UUID publicId, Authentication loggedInUser) {
//        Optional<User> foundUser = userRepository.findByUserNameIgnoreCase(loggedInUser.getName());
//        if (!foundUser.isPresent()){
//            throw new ApplicationOperationException("Logged in user not found");
//        }
//        User actionedBy = foundUser.get();
        User user = getUserByPublicId(publicId);
        if (user == null){
            throw new ApplicationOperationException("User not found");
        }
        user.setDeleted(true);
//        user.setModifiedBy(actionedBy.getPublicId().toString());
        userRepository.save(user);
    }

    @Override
    public Map<String, Boolean> validateUserRole(String roleName, UUID userPublicId) {
        User user = userRepository.findByRolesAndUserId(roleName, userPublicId);
        Map<String, Boolean> result = new HashMap<>();
        result.put("isValidRole", user != null);
        return result;
    }

    private User createCountyOfficer(CreateCountyUserDTO createCountyUserDTO, County county, SubCounty subCounty) throws Exception {

        if (userRepository.existsByContactEmail(createCountyUserDTO.contactEmail())) {
            throw new ApplicationOperationException("email already taken");
        }

        var user = User.builder()
                .userName(createCountyUserDTO.contactEmail())
                .firstName(createCountyUserDTO.firstName())
                .lastName(createCountyUserDTO.lastName())
                .otherName(createCountyUserDTO.otherName())
                .contactEmail(createCountyUserDTO.contactEmail())
                .contactPhonenumber(createCountyUserDTO.contactPhoneNumber())
                .verifiedEmail(false)
                .verifiedPhonenumber(false)
                .status(UserStatus.Active)
                .password(passwordEncoder.encode(createCountyUserDTO.userNationalId()))
                .clearPassword(createCountyUserDTO.userNationalId())
                .changePassword(true)
                .userNationalId(createCountyUserDTO.userNationalId())
                .typeOfUser(createCountyUserDTO.typeOfUser())
                .subCounty(subCounty)
                .county(county)
                .build();

        User savedUser = userRepository.save(user);
        if (savedUser.getTypeOfUser() == TypeOfUser.COUNTY_COOPERATIVE_OFFICER) {
            String upperCounty = county.getName().toUpperCase().replaceAll("[-\\s]+", "_");
            String roleFormatted = String.format("ROLE_%s_%s", upperCounty, savedUser.getTypeOfUser().name().toUpperCase());
            baseFile.createRolePrivileges(roleFormatted, collectCountyPrivileges());
            assignRoleToUser(new RoleDto(roleFormatted), savedUser.getPublicId());
        }

        messageHelper.convertAuditEventDto(EntityTypeDepartment.COUNTY_USER_CREATED,
                savedUser.getStatus().name().toLowerCase(),
                savedUser.getFullName(),
                "County user created.",
                user.getFullName(),
                user.getPublicId().toString());

        messageHelper.convertAndSendPasswordMessageDto(savedUser.getUsername(), savedUser.getClearPassword(), savedUser.getContactEmail(), savedUser.getFirstName());

        return savedUser;
    }

    private boolean isPasswordValid(String password) {
        if (password == null || password.length() < 8) {
            return false; // Check for minimum length
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUppercase = true;
            else if (Character.isLowerCase(c)) hasLowercase = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecialChar = true;
        }

        return hasUppercase && hasLowercase && hasDigit && hasSpecialChar;
    }

    private List<String> collectCountyPrivileges() {
        return Arrays.asList("READ_COOPERATIVES", "CREATE_COOPERATIVE", "READ_TASKS", "READ_WORKFLOW", "UPDATED_TASK");
    }
}

