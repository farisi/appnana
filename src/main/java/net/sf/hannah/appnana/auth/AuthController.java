package net.sf.hannah.appnana.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import net.sf.hannah.appnana.users.UserDto;

@Controller
public class AuthController {

    private final PasswordEncoder passwordEncoder;

    private final AuthService service;

    public AuthController(AuthService service, PasswordEncoder passwordEncoder) {
        this.service = service;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout, Model ui) {

        if (error != null) {
            ui.addAttribute("errorMsg", "Email atau password salah!");
        }
        if (logout != null) {
            ui.addAttribute("msg", "Anda sudah logout.");
        }
        return "auth/login";
    }

    @GetMapping("/my-profile")
    public String profile(Model ui) {
        UserDto profile = service.getLoginProfile();
        ui.addAttribute("user", profile);
        if (!ui.containsAttribute("resetPassword")) {
            ui.addAttribute("resetPassword", new ResetPassword(profile.email(), "", "", ""));
        }
        return "users/profile";
    }

    @PostMapping("/my-profile")
    public String resetPassword(@Valid @ModelAttribute("resetPassword") ResetPassword req, BindingResult result, RedirectAttributes redirect) {
        AuthDto user = service.findByEmail(req.email()).orElseThrow(() -> new RuntimeException(" email tidak ditemukan"));
        if (!passwordEncoder.matches(req.oldPassword(), user.password())) {
            result.rejectValue("oldPassword", "invalid", "Password lama tidak sesuai");
        }
        if (result.hasErrors()) {

            redirect.addFlashAttribute("org.springframework.validation.BindingResult.resetPassword", result);
            redirect.addFlashAttribute("resetPassword", req);
            redirect.addFlashAttribute("fail", "Gagal mengubah password!");
        } else {
            redirect.addFlashAttribute("success", "Berhasil mengubah password");
        }

        return "redirect:/my-profile";
    }

}
