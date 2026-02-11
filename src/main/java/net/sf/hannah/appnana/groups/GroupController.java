package net.sf.hannah.appnana.groups;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

@RequestMapping("/groups")
@Controller
public class GroupController {

    private final GroupService service;
    private final MessageSource message;

    private Logger log = LoggerFactory.getLogger(GroupController.class);

    public GroupController(GroupService service, MessageSource message) {
        this.service = service;
        this.message = message;
    }

    @GetMapping()
    public String index(@PageableDefault(size = 10, page = 0, sort = "displayName") Pageable pageable, Model ui) {
        log.info("Mulai method index..");
        Page<GroupDto> groups = service.groups(pageable);
        ui.addAttribute("items", groups);
        return "groups/index";
    }

    @GetMapping("/create")
    public String create(Model ui) {
        if (!ui.containsAttribute("group")) {
            ui.addAttribute("group", new GroupDto());
        }
        return "groups/create";
    }

    @PostMapping()
    public String store(@Valid @ModelAttribute("group") GroupDto group, BindingResult result, RedirectAttributes redirect, Locale locale) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.group", result);
            redirect.addFlashAttribute("group", group);
            redirect.addFlashAttribute("fail", message.getMessage("fail", null, locale));
            return "redirect:/groups/create";
        }
        service.store(group);
        redirect.addFlashAttribute("success", message.getMessage("success", null, locale));
        return "redirect:/groups";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable("id") Integer id, Model ui) {
        GroupDto group = service.findById(id);
        ui.addAttribute("group", group);
        return "groups/show";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") Integer id, Model ui) {
        GroupDto group = service.findById(id);
        ui.addAttribute("group", group);
        return "groups/edit";
    }

    @PatchMapping("/{id}")
    public String update(@PathVariable("id") Integer id) {
        return "redirect:/groups/" + id;
    }
}
