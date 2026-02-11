package net.sf.hannah.appnana.auth;

import net.sf.hannah.appnana.etc.PermissionType;

public record AuthPermissionDto(Long id,PermissionType name,String displayName) {

}
