package net.sf.hannah.appnana.users;

import java.util.HashSet;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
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
import net.sf.hannah.appnana.groups.GroupDto;
import net.sf.hannah.appnana.groups.GroupService;

@RequestMapping("/users")
@Controller
public class UserController {

    private final UserService usrSrv;
    private final GroupService groupService;

    public UserController(UserService usrSrv, GroupService groupService) {
        this.usrSrv = usrSrv;
        this.groupService = groupService;
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('USER_VIEW')")
    @GetMapping()
    public String index(@PageableDefault(size = 10, page = 0, sort = "name") Pageable pageable, Model ui) {
        Page<UserDto> users = usrSrv.users(pageable);
        ui.addAttribute("items", users);
        return "users/index";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('USER_CREATE')")
    @GetMapping("/create")
    public String create(Model ui) {
        List<GroupDto> groups = groupService.groups();
        ui.addAttribute("groups", groups);
        if (!ui.containsAttribute("user")) {
            ui.addAttribute("user", new UserRequest(null, null, null, "employee123", null, new HashSet<>(), null));
        }
        return "/users/create";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('USER_CREATE')")
    @PostMapping()
    public String store(@Valid @ModelAttribute("user") UserRequest user, BindingResult result, RedirectAttributes redirect) {

        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.user", result);
            redirect.addFlashAttribute("user", user);
            redirect.addFlashAttribute("fail", "Gagal menambahkan akun!");
            return "redirect:/users/create";
        }
        usrSrv.save(user);
        redirect.addFlashAttribute("success", "Berhasil menambahkan akun!");
        return "redirect:/users";
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable Long id, Model ui) {
        if (!ui.containsAttribute("user")) {
            ui.addAttribute("user", usrSrv.loadForUpdate(id));
        }
        List<GroupDto> groups = groupService.groups();
        ui.addAttribute("groups", groups);
        return "users/edit";
    }

    @PatchMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("user") UserUpdateRequest user, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.user", result);
            redirect.addFlashAttribute("user", usrSrv.loadForUpdate(id));
            redirect.addFlashAttribute("fail", "Gagal memperbaharui akun!");
            return "redirect:/users/" + user.id();
        }
        usrSrv.updateByDto(user);
        redirect.addFlashAttribute("success", "berhasil memperbaharui data!");
        return "redirect:/users";
    }

}
