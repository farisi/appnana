package net.sf.hannah.appnana.configs;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import ch.qos.logback.core.util.StringUtil;
import net.sf.hannah.appnana.auth.AuthPermissionDto;
import net.sf.hannah.appnana.etc.PermissionType;
import net.sf.hannah.appnana.groups.GroupRepository;
import net.sf.hannah.appnana.model.Group;
import net.sf.hannah.appnana.model.Role;
import net.sf.hannah.appnana.roles.RoleRepository;
import net.sf.hannah.appnana.users.UserRequest;
import net.sf.hannah.appnana.users.UserService;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roleRepo,
            GroupRepository groupRepo,
            UserService usrSrv,
            PasswordEncoder passwordEncoder) {
        return args -> {

            Set<PermissionType> enumPermissions = EnumSet.allOf(PermissionType.class);

            List<Role> existingRoles = roleRepo.findAll();

            for (PermissionType p : enumPermissions) {
                roleRepo.findByPermission(p)
                        .orElseGet(() -> {
                            Role newRole = new Role(p, "Role " + p.name());
                            return roleRepo.save(newRole);
                        });
            }

            for (Role r : existingRoles) {
                if (!enumPermissions.contains(r.getPermission())) {
                    System.out.println("Menghapus role usang: " + r.getPermission());
                    roleRepo.delete(r);
                }
            }

            Role role = roleRepo.findByPermission(PermissionType.SUPER_ACT).get();

            Set<AuthPermissionDto> roles = new HashSet<>(Set.of(new AuthPermissionDto(role.getId(), role.getPermission(), role.getDisplayName())));

            Group groupAdmin = groupRepo.findByName("admin")
                    .orElseGet(() -> groupRepo.save(new Group("admin", "Super Admin", "Group dengan akses full!")));

            groupRepo.findByName("officer")
                    .orElseGet(() -> groupRepo.save(new Group("officer", StringUtil.capitalizeFirstLetter("officer"), "Group dengan akses terbatas")));

            if (usrSrv.findByEmail("admin@appnana.sf").isEmpty()) {
                UserRequest userReq = new UserRequest(null, StringUtils.capitalize("administrator"), "admin@appnana.sf", "admin123", groupAdmin.getId(), roles, LocalDate.now().plusYears(1));
                usrSrv.save(userReq);
            }
        };
    }
}
