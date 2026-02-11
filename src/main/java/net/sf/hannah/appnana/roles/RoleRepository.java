package net.sf.hannah.appnana.roles;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import net.sf.hannah.appnana.etc.PermissionType;
import net.sf.hannah.appnana.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

    public Optional<Role> findByPermission(PermissionType permission);

    @Query("""
        SELECT p FROM Role p 
        WHERE p.id NOT IN (
            SELECT rr.id FROM Group gp Join gp.roles rr
            WHERE gp.id = :groupId
        )
    """)
    List<Role> findAllNotInGroup(@Param("groupId") Integer groupId);
}
