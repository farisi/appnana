package net.sf.hannah.appnana.auth;

import java.util.Set;

public record AuthGroupDto(String name, Set<AuthPermissionDto> permissions) {

}
