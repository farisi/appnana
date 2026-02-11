package net.sf.hannah.appnana.auth;

import net.sf.hannah.appnana.validators.PasswordMatches;

@PasswordMatches(message = "Password yang anda masukan tidak sama!")
public record ResetPassword(String email, String oldPassword, String newPassword, String confirmPassword) {

}
