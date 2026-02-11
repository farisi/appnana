package net.sf.hannah.appnana.users;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import net.sf.hannah.appnana.auth.AuthPermissionDto;

public record UserRequest(
        Long id,
        @NotBlank(message = "Nama tidak boleh kosong!")
        String name,
        @NotBlank(message = "Email tidak boleh kosong!")
        String email,
        String password,
        @NotNull(message = "Group harus dipilih!")
        Integer group,
        Set<AuthPermissionDto> roles,
        LocalDate expiredAt) implements UserPayload {

}
