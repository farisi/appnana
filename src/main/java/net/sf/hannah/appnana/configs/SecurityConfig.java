package net.sf.hannah.appnana.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(
                (auth) -> auth
                        //.requestMatchers("/users").hasAnyAuthority("SUPER_ACT", "USER_VIEW")
                        .requestMatchers("/resources/**", "/webjars/**", "/static/**", "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .requestMatchers("/.well-known/**").permitAll()
                        .anyRequest().authenticated()
        ).formLogin(form -> form
                .loginPage("/login").permitAll()
                .failureHandler((request, response, exception) -> {
                    if (exception instanceof CredentialsExpiredException) {
                        response.sendRedirect("/force-change-password");
                    } else {
                        response.sendRedirect("/login?error");
                    }
                })
                .defaultSuccessUrl("/", false)
                .failureUrl("/login?error=true")
        )
                .logout(logout -> logout
                .logoutUrl("/logout")
                .permitAll()
                );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // @Bean
    // public UserDetailsService userDetailsService(PasswordEncoder encoder) {
    //     UserDetails admin = User.withUsername("admin")
    //             .password(encoder.encode("password")) // encode di sini
    //             .roles("ADMIN")
    //             .build();
    //     UserDetails user = User.withUsername("user")
    //             .password(encoder.encode("123456")) // encode juga
    //             .roles("USER")
    //             .build();
    //     return new InMemoryUserDetailsManager(admin, user);
    // }
}
