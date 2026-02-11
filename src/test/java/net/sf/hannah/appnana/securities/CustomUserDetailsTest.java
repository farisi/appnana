package net.sf.hannah.appnana.securities;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import net.sf.hannah.appnana.auth.AuthDto;
import net.sf.hannah.appnana.auth.CustomUserDetails;

class CustomUserDetailsTest {

    @Test
    void whenPasswordExpiredAtIsNull_thenCredentialsExpired() {

        AuthDto user = new AuthDto(null, null, null, null, null, null, null);

        CustomUserDetails userDetails = new CustomUserDetails(user);

        assertFalse(userDetails.isCredentialsNonExpired(),
                "User baru (expiredAt null) harus dipaksa ganti password");
    }

    @Test
    void whenPasswordExpiredAtIsFuture_thenCredentialsValid() {
        AuthDto user = new AuthDto(null, null, null, null, LocalDate.now().plusDays(5), null, null);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        assertTrue(userDetails.isCredentialsNonExpired(),
                "Password belum expired (5 hari lagi), harus valid");
    }

    @Test
    void whenPasswordExpiredAtIsToday_thenCredentialsExpired() {
        AuthDto user = new AuthDto(null, null, null, null, LocalDate.now(), null, null);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        assertFalse(userDetails.isCredentialsNonExpired(),
                "Password expired hari ini, harus dipaksa ganti");
    }

    @Test
    void whenPasswordExpiredAtIsPast_thenCredentialsExpired() {
        AuthDto user = new AuthDto(null, null, null, null, LocalDate.now().minusDays(2), null, null);// 2 hari lalu

        CustomUserDetails userDetails = new CustomUserDetails(user);

        assertFalse(userDetails.isCredentialsNonExpired(),
                "Password expired 2 hari lalu, harus dipaksa ganti");
    }
}
