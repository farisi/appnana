package net.sf.hannah.appnana.users;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import net.sf.hannah.appnana.validators.users.PasswordMatch;

@PasswordMatch
public record UserUpdateRequest(
        @NotNull
        Long id,
        @NotBlank(message = "Nama tidak boleh kosong!")
        String name,
        @NotBlank(message = "Email tidak boleh kosong!")
        @Email
        String email,
        String password,
        String passwordConfirmation,
        @NotNull(message = "Group harus dipilih!")
        Integer group
        ) implements UserPayload {

}
