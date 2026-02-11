package net.sf.hannah.appnana.contracts;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@RequestMapping("/employees/{employeeId}")
@Controller
public class ContractController {

    private final ContractService service;

    public ContractController(ContractService service) {
        this.service = service;
    }

    @GetMapping("/contracts/create")
    public String create(@PathVariable("employeeId") Long employeeId, Model ui) {
        if (!ui.containsAttribute("contract")) {
            ui.addAttribute("contract", new ContractRequest(null, employeeId, null, null, null, null));
        }
        return "contracts/create";
    }

    @PostMapping("/contracts")
    public String store(@PathVariable("employeeId") Long employeeId, @Valid @ModelAttribute("contract") ContractRequest req, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {

            result.getAllErrors().forEach((a) -> System.out.println(a.getDefaultMessage()));

            redirect.addFlashAttribute("org.springframework.    validation.BindingResult.contract", result);
            redirect.addFlashAttribute("contract", req);
            redirect.addFlashAttribute("fail", "Gagal menyimpan data!");
            return "redirect:/employees/" + employeeId + "/contracts/create";
        }
        service.save(req);
        redirect.addFlashAttribute("success", "Berhasil menyimpan data!");
        return "redirect:/employees/" + employeeId;
    }

    @GetMapping("/contracts/{id}")
    public String edit(@PathVariable("employeeId") Long employeeId, @PathVariable("id") Long id, Model ui) {
        if (!ui.containsAttribute("contract")) {
            ui.addAttribute("contract", service.findById(id));
        }
        return "contracts/edit";
    }

    @PatchMapping("/contracts/{id}")
    public String update(@PathVariable("employeeId") Long employeeId, @PathVariable("id") Long id, @Valid @ModelAttribute("contract") ContractRequest req, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.contract", result);
            redirect.addFlashAttribute("contract", req);
            redirect.addFlashAttribute("fail", "Gagal menyimpan data!");
        } else {
            service.save(req);
            redirect.addFlashAttribute("success", "Berhasil menyimpan data!");
        }
        return "redirect:/employees/" + employeeId;
    }

}
