package net.sf.hannah.appnana.groups;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.model.Group;
import net.sf.hannah.appnana.model.Role;
import net.sf.hannah.appnana.roles.RoleDto;
import net.sf.hannah.appnana.roles.RoleRepository;
import net.sf.hannah.appnana.users.UserRepository;

@Transactional(readOnly = true)
@Service
public class GroupConcreate implements GroupService {

    private final GroupRepository repo;
    private final UserRepository usrRepo;
    private final RoleRepository roleRepo;

    public GroupConcreate(GroupRepository repo, UserRepository usrRepo, RoleRepository roleRepo) {
        this.repo = repo;
        this.usrRepo = usrRepo;
        this.roleRepo = roleRepo;
    }

    @Transactional
    @Override
    public GroupDto store(GroupDto req) {

        Group group;
        if (req.getId() == null) {
            group = new Group();
        } else {
            group = repo.findById(req.getId()).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        }
        group.setName(req.getName());
        group.setDisplayName(req.getDisplayName());
        group.setDesc(req.getDesc());
        Group newGroup = repo.save(group);
        return new GroupDto(newGroup.getName(), newGroup.getDisplayName(), newGroup.getDesc());
    }

    @Override
    public Page<GroupDto> groups(Pageable page) {
        return repo.findAll(page).map(c -> new GroupDto(c.getId(), c.getName(), c.getDisplayName(), c.getDesc()));
    }

    @Override
    public GroupDto findById(Integer id) {
        Group g = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        Set<RoleDto> roles = g.getRoles().stream().map(c -> RoleDto.fromRole(c)).collect(Collectors.toSet());

        return new GroupDto(g.getId(), g.getName(), g.getDisplayName(), g.getDesc(), roles);
    }

    @Transactional
    @Override
    public void destroy(Integer id) {
        if (usrRepo.existsByGroupId(id)) {
            throw new IllegalStateException("Data masih digunakan!");
        }
        repo.deleteById(id);
    }

    @Transactional
    @Override
    public GroupDto addPermission(Integer id, Set<Long> req) {
        Group g = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        req.forEach(rq -> System.out.println(" rq " + rq));
        Set<Role> roles = req.stream()
                .map(r -> roleRepo.findById(r).orElseThrow()) // tidak SELECT, hanya proxy
                .collect(Collectors.toSet());

        // g.setRoles(roles);
        roles.forEach(r -> {
            System.out.println(" r " + r.toString());
            g.addRole(r);
        });
        g.getRoles().forEach(r -> System.out.println(r.toString()));
        Group updatedGroup = repo.save(g);
        Set<RoleDto> dtoRoles = updatedGroup.getRoles().stream().map(r -> RoleDto.fromRole(r)).collect(Collectors.toSet());
        return new GroupDto(updatedGroup.getId(), updatedGroup.getName(), updatedGroup.getDisplayName(), updatedGroup.getDesc(), dtoRoles);
    }

    @Override
    public List<GroupDto> groups() {
        return repo.findAll().stream().map(g -> {
            Set<RoleDto> dtoRoles = g.getRoles().stream().map(r -> RoleDto.fromRole(r)).collect(Collectors.toSet());
            return new GroupDto(g.getId(), g.getName(), g.getDisplayName(), g.getDesc(), dtoRoles);
        }).toList();
    }
}
