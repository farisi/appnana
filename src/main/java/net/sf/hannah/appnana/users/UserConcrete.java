package net.sf.hannah.appnana.users;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.auth.AuthPermissionDto;
import net.sf.hannah.appnana.groups.GroupRepository;
import net.sf.hannah.appnana.model.Group;
import net.sf.hannah.appnana.model.Role;
import net.sf.hannah.appnana.model.User;
import net.sf.hannah.appnana.roles.RoleRepository;

@Transactional(readOnly = true)
@Service
public class UserConcrete implements UserService {

    private final UserRepository repo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final GroupRepository groupRepo;
    private final static Logger logger = LoggerFactory.getLogger(UserConcrete.class);

    public UserConcrete(UserRepository repo, GroupRepository groupRepo, RoleRepository roleRepo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.groupRepo = groupRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Override
    public User save(UserRequest req) {
        return store(req);
    }

    @Transactional
    @Override
    public UserDto saveByDto(UserRequest req) {
        User user = store(req);
        return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getGroup().getDisplayName(), user.getExpiredAt());
    }

    private User store(UserRequest req) {
        User user;
        Group group = getGroup(req.group());
        Set<Role> roles = getRoles(req.roles());
        if (req.id() == null) {
            user = repo.save(new User(
                    req.name(), req.email(), passwordEncoder.encode(req.password()), group, roles, req.expiredAt()
            ));
        } else {
            // Update existing user
            user = repo.findById(req.id()).orElseThrow(() -> {
                logger.error("data pegawai dengan id= " + req.id() + " tidak bisa ditemukan!");
                return new RuntimeException(" data pegawai dengan id= " + req.id() + " tidak bisa ditemukan!");
            });
            user.setEmail(req.email());
            user.setName(req.name());
            user.setGroup(group);
            req.roles().forEach(p -> {
                Role r = roleRepo.getReferenceById(p.id());
                user.addRole(r);
            });
            user.setExpiredAt(req.expiredAt());
        }
        return user;
    }

    @Transactional
    @Override
    public void updateByDto(UserUpdateRequest req) {
        User user = repo.findById(req.id()).orElseThrow(() -> new RuntimeException(" User tidak ditemukan!"));

        user.setName(req.name());
        user.setEmail(req.email());

        Group group = getGroup(req.group());
        user.setGroup(group);

        if (req.password() != null && !req.password().isBlank()) {
            System.out.println(" password sebelum diencript " + req.password());
            user.setPassword(passwordEncoder.encode(req.password()));
        }

        // Pastikan expiredAt tidak null - jika null set ke 90 hari ke depan
        if (user.getExpiredAt() == null) {
            System.out.println(" akan update password expired at ");
            user.setExpiredAt(LocalDate.now().plusDays(90));
        }

        repo.save(user);
    }

    private Group getGroup(Integer id) {
        if (id == null) {
            return groupRepo.findByName("officer").get();
        } else {
            return groupRepo.getReferenceById(id);
        }
    }

    private Set<Role> getRoles(Set<AuthPermissionDto> permissions) {

        if (permissions != null) {
            return permissions.stream().map(pd -> {
                if (pd.id() == null) {
                    return roleRepo.findByPermission(pd.name()).orElse(null);
                } else {
                    return roleRepo.getReferenceById(pd.id());
                }
            })
                    .collect(Collectors.toSet());
        }

        return null;
    }

    @Override
    public Page<UserDto> users(Pageable page) {
        return repo.findAll(page)
                .map(c -> new UserDto(c.getId(), c.getName(), c.getEmail(), c.getGroup().getDisplayName(), c.getExpiredAt()));
    }

    @Override
    public UserDto findById(Long id) {
        User u = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman yang anda cari tidak ditemukan!"));
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getGroup().getDisplayName(), u.getExpiredAt());
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repo.findByEmail(email);
    }

    @Override
    public void saveEntity(User u) {
        repo.save(u);
    }

    @Override
    public UserUpdateRequest loadForUpdate(Long id) {
        User u = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman yang anda cari tidak ditemukan!"));
        return new UserUpdateRequest(
                u.getId(),
                u.getName(),
                u.getEmail(),
                null,
                null,
                u.getGroup().getId()
        );
    }
}
