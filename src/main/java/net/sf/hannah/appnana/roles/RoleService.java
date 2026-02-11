package net.sf.hannah.appnana.roles;

import java.util.List;

public interface RoleService {

    public List<RoleDto> findPermissionsNotInGroup(Integer groupId);
}
