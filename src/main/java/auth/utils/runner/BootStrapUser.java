package auth.utils.runner;

import auth.dto.datatypes.TypeOfUser;
import auth.dto.request.CreateUserDTO;
import auth.dto.request.RoleDto;
import auth.entity.Role;
import auth.entity.User;
import auth.repository.PrivilegeRepository;
import auth.repository.RoleRepository;
import auth.service.BatchJobService;
import auth.service.PrivilegeService;
import auth.service.RoleService;
import auth.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

//@Transactional
@Component
public class BootStrapUser extends BaseFile implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BootStrapUser.class);
    private final UserService userService;
    private final BatchJobService batchJobService;

    public BootStrapUser(RoleService roleService, RoleRepository roleRepository, PrivilegeRepository privilegeRepository, PrivilegeService privilegeService, UserService userService, BatchJobService batchJobService) {
        super(roleService, roleRepository, privilegeRepository, privilegeService);
        this.userService = userService;
        this.batchJobService = batchJobService;
    }

    @Override
    public void run(String... args) throws Exception {
        Role rolePrivileges = createRolePrivileges("ROLE_ADMINISTRATOR", Arrays.asList("CREATE_USER", "READ_USERS", "UPDATE_USER",
                "DELETE_USER", "READ_PRODUCTS", "CREATE_PRODUCT", "UPDATE_PRODUCT", "DELETE_PRODUCT",
                "READ_FILES", "VIEW_FILE", "UPLOAD_FILE", "CREATE_LIKE", "READ_LIKES", "CREATE_COMMENT",
                "UPDATE_COMMENT","READ_COMMENT", "DELETE_COMMENT"));

        CreateUserDTO req = new CreateUserDTO();
        req.setFirstName("evans");
        req.setLastName("devevans");
        req.setOtherName("Other name");
        req.setContactEmail("testing@yopmail.com");
        req.setUserNationalId("123456789");
        req.setContactPhoneNumber("0765432345");
        req.setTypeOfUser(TypeOfUser.INTERNAL);

        User user = userService.createUser(req);
        userService.assignRoleToUser(new RoleDto(rolePrivileges.getName()), user.getPublicId());

        batchJobService.processCountyImport();
    }
}


