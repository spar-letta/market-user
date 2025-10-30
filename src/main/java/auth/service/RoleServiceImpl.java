package auth.service;

import auth.dto.request.CreateRoleDTO;
import auth.dto.request.RolePrivilegeDto;
import auth.entity.Privilege;
import auth.entity.Role;
import auth.repository.PrivilegeRepository;
import auth.repository.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;

    public RoleServiceImpl(RoleRepository roleRepository, PrivilegeRepository privilegeRepository) {
        this.roleRepository = roleRepository;
        this.privilegeRepository = privilegeRepository;
    }

    @Override
    public Role createRole(CreateRoleDTO createRoleDTO) throws Exception {
        Optional<Role> optionalRole = roleRepository.findByNameIgnoreCase(createRoleDTO.getName());

        if (!optionalRole.isPresent()) {
            Role role = new Role();
            role.setName(createRoleDTO.getName());
            role.setDescription(createRoleDTO.getDescription());
            role.getAccess().addAll(createRoleDTO.getAccess());
            return roleRepository.save(role);
        }else{
            Role role1 = optionalRole.get();
            role1.getAccess().clear();
            role1.getAccess().addAll(createRoleDTO.getAccess());
            return roleRepository.save(role1);
        }
    }

    @Override
    public Page<Role> getAllRoles(String searchParam, Pageable pageable) {
        if (searchParam != null){
            return roleRepository.findByNameIgnoreCaseAndDeletedFalse(searchParam, pageable);
        }

        List<Role> roles = roleRepository.findAllAndDeletedIsFalse();

        List<Role> roleList = new ArrayList<>(roles);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), roleList.size());
        List<Role> pagedList = roleList.subList(start, end);

        return new PageImpl<>(pagedList, pageable, roleList.size());
    }

    @Override
    public Role assignPrivilegeToRole(UUID rolePublicId, RolePrivilegeDto request) throws Exception {
        Role role = validateRole(rolePublicId);
        List<Privilege> allPrivileges = new ArrayList<>();
        request.getPrivilegeUUIDs().forEach(itemId -> {
            Privilege privilege = privilegeRepository.findByPublicId(itemId);
            if(privilege != null) {
                allPrivileges.add(privilege);
            }
        });

        if(!allPrivileges.isEmpty()) {
            allPrivileges.forEach(privilege -> {
                role.addPrivilege(privilege);
            });
        }
        return roleRepository.save(role);
    }

    private Role validateRole(UUID rolePublicId) throws Exception {
        Optional<Role> optionalRole = roleRepository.findByPublicIdAndDeletedIsFalse(rolePublicId);
        if (optionalRole.isPresent()) {
            return optionalRole.get();
        }else {
            throw new Exception("Role does not exist");
        }
    }
}
