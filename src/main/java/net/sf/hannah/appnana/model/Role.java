package net.sf.hannah.appnana.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.PermissionType;

@Entity
@Table(name = "permissions")
public class Role extends LargeEntity {

    @Enumerated(EnumType.STRING)
    private PermissionType permission;

    @Column(name = "display_name")
    private String displayName;

    public Role(){}
    public Role(PermissionType permission, String displayName){
        this.permission=permission;
        this.displayName=displayName;
    }

    public Role(Long id, PermissionType permission, String displayName){
        this.permission=permission;
        this.displayName=displayName;
        setId(id);
    }

    public PermissionType getPermission() {
        return permission;
    }

    public void setPermission(PermissionType permission) {
        this.permission = permission;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isNew(){
        return getId()==null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Role{");
        sb.append("id=").append(getId());
        sb.append(", permission=").append(permission);
        sb.append(", displayName=").append(displayName);
        sb.append(", created_at=").append(getCreatedAt());
        sb.append(", updated_at=").append(getUpdatedAt());
        sb.append('}');
        return sb.toString();
    }

}
