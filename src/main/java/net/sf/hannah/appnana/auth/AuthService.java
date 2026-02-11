package net.sf.hannah.appnana.auth;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.model.Role;
import net.sf.hannah.appnana.users.UserDto;
import net.sf.hannah.appnana.users.UserRepository;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository repo;

    public AuthService(UserRepository repo) {
        this.repo = repo;
    }

    public Optional<AuthDto> findByEmail(String email) {
        Optional<AuthDto> auth = repo.findByEmail(email)
                .map(u -> {
                    Set<AuthPermissionDto> groupPermissions = getRoles(u.getGroup().getRoles());
                    AuthGroupDto group = new AuthGroupDto(u.getGroup().getName(), groupPermissions);
                    Set<AuthPermissionDto> userPermissions = getRoles(u.getRoles());
                    return new AuthDto(
                            u.getId(),
                            u.getName(),
                            u.getEmail(),
                            u.getPassword(),
                            u.getExpiredAt(),
                            group,
                            userPermissions);
                });

        return auth;

    }

    private Set<AuthPermissionDto> getRoles(Set<Role> roles) {
        Set<AuthPermissionDto> permissions = roles.stream().map(
                p -> new AuthPermissionDto(p.getId(), p.getPermission(), p.getDisplayName())
        ).collect(Collectors.toSet());
        return permissions;
    }

    public UserDto getLoginProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails cud = (CustomUserDetails) auth.getPrincipal();

        return new UserDto(cud.getId(), cud.getFullname(), cud.getUsername(), cud.groupName(), cud.getExpiredAt());
    }
}
