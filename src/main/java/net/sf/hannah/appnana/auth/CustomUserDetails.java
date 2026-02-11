package net.sf.hannah.appnana.auth;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CustomUserDetails implements UserDetails {

    private final AuthDto user;

    public CustomUserDetails(AuthDto user) {
        this.user = user;
    }

    public Long getId() {
        return user.id();
    }

    public String getEmail() {
        return user.email();
    }

    public String groupName() {
        if (user.group() != null) {
            return user.group().name();
        } else {
            return "Does not have group";
        }
    }

    public LocalDate getExpiredAt() {
        return user.expiredAt();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<AuthPermissionDto> roles = new HashSet<>(
                Optional.ofNullable(user.permissions()).orElseGet(Set::of)
        );
        if (user.group() != null) {
            AuthGroupDto userGroup = user.group();
            if (userGroup != null && userGroup.permissions() != null) {
                roles.addAll(userGroup.permissions());
            }
        }

        List<GrantedAuthority> authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority(r.name().toString()))
                .collect(Collectors.toList());

        return authorities;
    }

    public String getFullname() {
        return user.name();
    }

    @Override
    public String getPassword() {
        return user.password();
    }

    @Override
    public String getUsername() {
        return user.email();
    }

    @Override
    public boolean isAccountNonExpired() {

        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        // TODO Auto-generated method stub
        LocalDate expiredAt = user.expiredAt();

        if (expiredAt == null) {
            return false; // user baru → wajib ganti password
        }
        return expiredAt.isAfter(LocalDate.now());
        //return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
