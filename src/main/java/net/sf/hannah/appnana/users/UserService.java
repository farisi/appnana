package net.sf.hannah.appnana.users;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import net.sf.hannah.appnana.model.User;

public interface UserService {

    public User save(UserRequest user);

    public UserDto saveByDto(UserRequest req);

    public Page<UserDto> users(Pageable page);

    public UserDto findById(Long id);

    public UserUpdateRequest loadForUpdate(Long id);

    public Optional<User> findByEmail(String email);

    public void saveEntity(User u);

    public void updateByDto(UserUpdateRequest user);
}
