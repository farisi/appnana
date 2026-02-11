package net.sf.hannah.appnana.departement;

import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@RequestMapping("/departments")
@Controller
public class DepartmentController {

    private final DepartmentService service;
    private final MessageSource message;

    public DepartmentController(DepartmentService service, MessageSource message) {
        this.service = service;
        this.message = message;
    }

    public String getMethodName(@RequestParam String param) {
        return new String();
    }

    @GetMapping("")
    public String index(Model ui) {
        List<DepartmentDto> items = service.findAll();
        ui.addAttribute("items", items);
        return "departments/index";
    }

    @GetMapping("/create")
    public String create(Model ui) {
        if (!ui.containsAttribute("department")) {
            ui.addAttribute("department", new DepartmentDto(null, "", ""));
        }
        return "departments/create";
    }

    @PostMapping("")
    public String store(@Valid @ModelAttribute("department") DepartmentDto department,
            BindingResult result,
            RedirectAttributes redirect, Locale locale) {

        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.department", result);
            redirect.addFlashAttribute("department", department);
            redirect.addFlashAttribute("fail", message.getMessage("fail", null, locale));
            return "redirect:/departments/create";
        }
        service.addDepartment(department);
        redirect.addFlashAttribute("success", message.getMessage("success", null, locale));
        return "redirect:/departments";
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable("id") Long id, Model ui) {

        if (!ui.containsAttribute("department")) {
            ui.addAttribute("department", service.getDepartmentById(id));
        }
        return "departments/edit";
    }

    @PatchMapping("/{id}")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("department") DepartmentDto department,
            BindingResult result,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.department", result);
            redirect.addFlashAttribute("department", department);
            redirect.addFlashAttribute("fail", "Gagal menambah departemen!");
            return "redirect:/departments/" + id;
        }
        service.updateDepartment(department);
        redirect.addFlashAttribute("success", "Berhasil memperbaharui departemen!");
        return "redirect:/departments";
    }

    @DeleteMapping("/{id}")
    public String destroy(@PathVariable Long id, RedirectAttributes redirect, Locale locale) {
        try {
            service.deleteDepartment(id);
            redirect.addFlashAttribute("success", message.getMessage("success.delete", null, locale));

        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("fail", message.getMessage("fail.delete", null, locale));
        }
        return "redirect:/departments";
    }
}
