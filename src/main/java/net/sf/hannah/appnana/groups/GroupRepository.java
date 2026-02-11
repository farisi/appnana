package net.sf.hannah.appnana.groups;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.model.Group;

public interface GroupRepository extends JpaRepository<Group, Integer> {

    Optional<Group> findByName(String name);
}
