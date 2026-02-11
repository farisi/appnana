package net.sf.hannah.appnana.groups;

import java.util.List;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.sf.hannah.appnana.roles.RoleDto;
import net.sf.hannah.appnana.roles.RoleService;

@RestController
@RequestMapping("/api/groups/{groupId}/permissions")
public class GroupPermissionController {

    private final RoleService roleSrv;
    private final GroupService groupSrv;

    public GroupPermissionController(RoleService roleSrv, GroupService groupSrv) {
        this.roleSrv = roleSrv;
        this.groupSrv = groupSrv;
    }

    @GetMapping()
    public ResponseEntity<List<RoleDto>> create(@PathVariable("groupId") Integer groupId, Model ui) {
        return ResponseEntity.ok(roleSrv.findPermissionsNotInGroup(groupId));
    }

    @PatchMapping()
    public ResponseEntity<?> update(@PathVariable("groupId") Integer groupId, @RequestBody Set<Long> roles) {
        GroupDto group = groupSrv.addPermission(groupId, roles);
        return ResponseEntity.ok(group);
    }

}
