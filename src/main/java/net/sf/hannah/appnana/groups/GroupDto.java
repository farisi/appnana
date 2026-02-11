package net.sf.hannah.appnana.groups;

import java.util.HashSet;
import java.util.Set;

import javax.swing.GroupLayout.Group;

import jakarta.validation.constraints.NotBlank;
import net.sf.hannah.appnana.roles.RoleDto;
import net.sf.hannah.appnana.validators.UniqueValue;

@UniqueValue(field = "name", entity = Group.class)
public class GroupDto {

    private Integer id;
    @NotBlank(message = "Nama tidak boleh kosong!")
    private String name;

    @NotBlank(message = "Tampilan nama tidak boleh kosong!")
    private String displayName;
    private String desc;
    private Set<RoleDto> roles = new HashSet<>();

    public GroupDto() {
    }

    public GroupDto(String name, String displayName, String desc) {
        this.desc = desc;
        this.displayName = displayName;
        this.name = name;
    }

    public GroupDto(String name, String displayName) {
        this.name = name;
        this.displayName = displayName;
    }

    public GroupDto(Integer id, String name, String displayName, String desc) {
        this.desc = desc;
        this.displayName = displayName;
        this.name = name;
        this.id = id;
    }

    public GroupDto(Integer id, String name, String displayName, String desc, Set<RoleDto> roles) {
        this.desc = desc;
        this.displayName = displayName;
        this.name = name;
        this.id = id;
        this.roles = roles;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDesc() {
        return desc;
    }

    public Set<RoleDto> getRoles() {
        return roles;
    }

    public void addRole(RoleDto role) {
        roles.add(role);
    }

    public void setRoles(Set<RoleDto> roles) {
        this.roles = roles;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("GroupDto{");
        sb.append("id=").append(id);
        sb.append(", name=").append(name);
        sb.append(", displayName=").append(displayName);
        sb.append(", desc=").append(desc);
        sb.append('}');
        return sb.toString();
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

}
