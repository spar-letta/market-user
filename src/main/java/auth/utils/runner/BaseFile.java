package auth.utils.runner;

import auth.dto.request.CreateRoleDTO;
import auth.dto.request.PrivilegeDto;
import auth.dto.request.RolePrivilegeDto;
import auth.entity.Privilege;
import auth.entity.Role;
import auth.repository.PrivilegeRepository;
import auth.repository.RoleRepository;
import auth.service.PrivilegeService;
import auth.service.RoleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BaseFile {
    private static final Logger log = LoggerFactory.getLogger(BaseFile.class);
    private final RoleService roleService;
    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final PrivilegeService privilegeService;

    public Role createRolePrivileges(String roleName, List<String> privileges) throws Exception {
        // Create the role
        Role role = createRole(roleName);

        // Use findOrCreate pattern for privileges
        Set<Privilege> privilegeList = privileges.stream()
                .map(name -> findOrCreatePrivilege(name))
                .collect(Collectors.toSet());

        // Extract UUIDs
        List<UUID> privilegeUUIDs = privilegeList.stream()
                .map(Privilege::getPublicId)
                .collect(Collectors.toList());

        // Assign privileges to the role
        roleService.assignPrivilegeToRole(role.getPublicId(), new RolePrivilegeDto(privilegeUUIDs));

        return role;
    }


    private Role createRole(String roleName) throws Exception {
        Optional<Role> optionalRole = roleRepository.findByNameIgnoreCase(roleName);
        if (!optionalRole.isPresent()) {
            Role role = roleService.createRole(new CreateRoleDTO(roleName, roleName + " created", Collections.emptyList()));
            return role;
        }
        return optionalRole.get();
    }

    private Set<Privilege> createPrivileges(List<String> privileges, Role role) {
        if (privileges.isEmpty()) {
            return new HashSet<>();
        }

        Set<Privilege> privilegesList = new HashSet<>();
        privileges.forEach(privilegeName -> {
            Privilege privilege = findOrCreatePrivilege(privilegeName);
            privilegesList.add(privilege);
        });

        return privilegesList;
    }

    @Transactional
    public Privilege findOrCreatePrivilege(String name) {
        return privilegeRepository.findByNameIgnoreCaseAndDeletedIsFalse(name)
                .orElseGet(() -> {
                    try {
                        Privilege newPrivilege = new Privilege();
                        newPrivilege.setName(name);
                        return privilegeRepository.save(newPrivilege);
                    } catch (DataIntegrityViolationException e) {
                        // Another thread might have created it, so fetch again
                        return privilegeRepository.findByNameIgnoreCaseAndDeletedIsFalse(name)
                                .orElseThrow(() -> new RuntimeException("Privilege creation failed and retry also failed", e));
                    }
                });
    }

}
