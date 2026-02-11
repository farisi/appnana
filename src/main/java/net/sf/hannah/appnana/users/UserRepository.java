package net.sf.hannah.appnana.users;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    public Optional<User> findByEmail(String username);

    boolean existsByGroupId(Integer id);

}
