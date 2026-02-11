package net.sf.hannah.appnana.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PasswordController {

    @GetMapping("/change-password")
    public String showChangePasswordPage() {
        return "auth/change-password"; // thymeleaf template
    }
}
