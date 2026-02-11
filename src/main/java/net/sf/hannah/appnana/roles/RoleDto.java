package net.sf.hannah.appnana.roles;

import net.sf.hannah.appnana.etc.PermissionType;
import net.sf.hannah.appnana.model.Role;

public record RoleDto(Long id, PermissionType name, String displayName) {

    public static RoleDto fromRole(Role c) {
        return new RoleDto(c.getId(), c.getPermission(), c.getDisplayName());
    }
}
