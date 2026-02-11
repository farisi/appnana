package net.sf.hannah.appnana.auth;

import java.time.LocalDate;
import java.util.Set;

public record AuthDto(
        Long id, String name, String email, String password, LocalDate expiredAt,
        AuthGroupDto group, Set<AuthPermissionDto> permissions) {

}
