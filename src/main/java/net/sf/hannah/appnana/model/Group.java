package net.sf.hannah.appnana.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.PermissionType;

@Entity
@Table(name = "groups")
public class Group extends SmallEntity {

    public Group() {
    }

    public Group(Integer id, String name, String displayName, String desc) {
        setId(id);
        this.name = name;
        this.displayName = displayName;
        this.desc = desc;
    }

    public Group(String name, String displayName, String desc) {
        this.name = name;
        this.displayName = displayName;
        this.desc = desc;
    }

    public Group(String name, String displayName, String desc, Set<Role> roles) {
        this.name = name;
        this.displayName = displayName;
        this.desc = desc;
        this.roles.addAll(roles);
    }

    @Column(length = 20, unique = true)
    private String name;

    @Column(length = 40, name = "display_name")
    private String displayName;

    @Column(name = "description")
    private String desc;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "group_permission",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Role> roles = new HashSet<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void addRole(Role role) {
        getRoles().add(role);
    }

    public Role getRole(PermissionType name) {
        return getRole(name, false);
    }

    public Role getRole(Long id) {
        for (Role role : getRoles()) {
            if (!role.isNew()) {
                Long compId = role.getId();
                if (compId.equals(id)) {
                    return role;
                }
            }
        }
        return null;
    }

    public Role getRole(PermissionType permission, boolean ignoreNew) {
        for (Role role : getRoles()) {
            PermissionType compName = role.getPermission();
            if (compName != null && compName.equals(permission)) {
                if (!ignoreNew || !role.isNew()) {
                    return role;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Group{");
        sb.append("id=").append(getId());
        sb.append(",name=").append(name);
        sb.append(",displayName=").append(displayName);
        sb.append(",desc=").append(desc);
        sb.append("}");
        return sb.toString();
    }
}
