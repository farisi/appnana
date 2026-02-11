package net.sf.hannah.appnana.users;

import java.time.LocalDate;

public record UserDto(Long id, String name, String email, String group, LocalDate expiredAt) {

}
