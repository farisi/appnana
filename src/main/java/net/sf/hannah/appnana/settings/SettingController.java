package net.sf.hannah.appnana.settings;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings")
public class SettingController {

    @GetMapping()
    public String index(Model ui) {
        return "settings/index";
    }
}
