package net.sf.hannah.appnana.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.PermissionType;

@Entity
@Table(name = "users")
public class User extends LargeEntity {

    @Column(unique = true)
    private String email;

    @Column(length = 40)
    private String name;

    private String password;

    @Column(name = "password_expired_at", nullable = true)
    private LocalDate expiredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private Group group;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    Employee employee;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_permission",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Role> roles = new HashSet<>();

    public User() {
    }

    public User(String name, String email, String password) {

        this.password = password;
        this.email = email;
        this.name = name;
    }

    public User(String name, String email, String password, Group group) {

        this.password = password;
        this.email = email;
        this.name = name;
        this.group = group;
    }

    public User(String name, String email, String password, Group group, Set<Role> roles, LocalDate expiredAt) {

        this.password = password;
        this.email = email;
        this.name = name;
        this.group = group;
        this.expiredAt = expiredAt;
        this.roles.addAll(roles);
    }

    public User(String name, String email, String password, Group group, LocalDate expiredAt) {

        this.password = password;
        this.email = email;
        this.name = name;
        this.group = group;
        this.expiredAt = expiredAt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(LocalDate expiredAt) {
        this.expiredAt = expiredAt;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void addRole(Role role) {
        if (role.isNew()) {
            getRoles().add(role);
        }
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
        sb.append("User{");
        sb.append("id=").append(getId());
        sb.append(",name=").append(getName());
        sb.append(",email=").append(email);
        sb.append(",expiredAt=").append(expiredAt);
        sb.append(",createdAt=").append(getCreatedAt());
        sb.append(",updatedAt").append(getUpdatedAt());
        sb.append('}');
        return sb.toString();
    }

}
