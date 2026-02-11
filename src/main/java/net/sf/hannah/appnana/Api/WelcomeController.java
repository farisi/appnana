package net.sf.hannah.appnana.Api;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.sf.hannah.appnana.welcomes.WelcomeService;

@RequestMapping("/api/welcome")
@RestController("ApiWelcomeController")
public class WelcomeController {

    private final WelcomeService service;

    public WelcomeController(WelcomeService service) {
        this.service = service;
    }

    @GetMapping("/employees")
    public ResponseEntity<Map<String, Long>> countEmployees() {
        Map<String, Long> balikan = new HashMap<>();
        balikan.put("total", service.totalEmployee());
        return ResponseEntity.ok(balikan);
    }
}
