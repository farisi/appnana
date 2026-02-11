package net.sf.hannah.appnana.positions;

import java.util.Arrays;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/positions")
public class PositionController {

    private final PositionService service;
    private final MessageSource message;

    public PositionController(PositionService service, MessageSource message) {
        this.service = service;
        this.message = message;
    }

    @GetMapping()
    public String index(Model ui) {
        ui.addAttribute("items", service.findAll());
        return "positions/index";
    }

    @GetMapping("/create")
    public String create(Model ui) {
        if (!ui.containsAttribute("position")) {
            ui.addAttribute("position", new PositionDto(null, null, null, null));
        }
        return "positions/create";
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable("id") Long id, Model ui) {
        PositionDto position = service.read(id);
        ui.addAttribute("position", position);
        return "positions/edit";
    }

    @PostMapping()
    public String store(@Valid @ModelAttribute("position") PositionDto position, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            result.getAllErrors().forEach(err -> {
                System.out.println("ObjectName: " + err.getObjectName());
                System.out.println("Code: " + Arrays.toString(err.getCodes()));
                System.out.println("DefaultMessage: " + err.getDefaultMessage());
            });

            redirect.addFlashAttribute("position", position);
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.position", result);
            return "redirect:/positions/create";
        }
        service.create(position);
        return "redirect:/positions";
    }

    @PatchMapping("/{id}")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("position") PositionDto position, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            result.getAllErrors().forEach(err -> {
                System.out.println("ObjectName: " + err.getObjectName());
                System.out.println("Code: " + Arrays.toString(err.getCodes()));
                System.out.println("DefaultMessage: " + err.getDefaultMessage());
            });

            redirect.addFlashAttribute("position", position);
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.position", result);
            return "redirect:/positions/" + id;
        }
        service.update(id, position);
        return "redirect:/positions";
    }

    @DeleteMapping("/{id}")
    public String destroy(@PathVariable("id") Long id, RedirectAttributes redirect, Locale locale) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("success", message.getMessage("success.delete", null, locale));

        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("fail", message.getMessage("fail.delete", null, locale));
        }
        return "redirect:/positions";
    }
}
