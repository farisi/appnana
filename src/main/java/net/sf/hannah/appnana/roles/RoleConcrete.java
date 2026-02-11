package net.sf.hannah.appnana.roles;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class RoleConcrete implements RoleService {

    private final RoleRepository repo;

    public RoleConcrete(RoleRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<RoleDto> findPermissionsNotInGroup(Integer groupId) {
        return repo.findAllNotInGroup(groupId).stream().map(c -> new RoleDto(c.getId(), c.getPermission(), c.getDisplayName())).toList();
    }

}
