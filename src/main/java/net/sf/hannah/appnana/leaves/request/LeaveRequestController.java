package net.sf.hannah.appnana.leaves.request;

import java.util.List;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import net.sf.hannah.appnana.approval.instances.ApprovalInstanceService;
import net.sf.hannah.appnana.auth.CustomUserDetails;
import net.sf.hannah.appnana.employees.EmployeeDto;
import net.sf.hannah.appnana.employees.EmployeeService;

import net.sf.hannah.appnana.model.ApprovalInstance;

@RequestMapping("/leaves/request")
@Controller
public class LeaveRequestController {

    private final MessageSource message;
    private final LeaveRequestService lrs;
    private final EmployeeService empSrv;
    private final ApprovalInstanceService appInstSrv;

    public LeaveRequestController(LeaveRequestService lrs,
            EmployeeService empSrv, MessageSource message,
            ApprovalInstanceService appInstSrv
    ) {
        this.lrs = lrs;
        this.empSrv = empSrv;
        this.message = message;
        this.appInstSrv = appInstSrv;
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ACT','LEAVE_REQUEST_VIEW')")
    @GetMapping()
    public String index(@PageableDefault(page = 0, size = 10, sort = {"startDate"}) Pageable page, Model ui) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        String email = user.getEmail();
        Page<LeaveRequestDto> leaves;
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("SUPER_ACT"))) {
            leaves = lrs.all(page);
        } else {
            leaves = lrs.findByEmail(email, page);
        }

        ui.addAttribute("items", leaves);
        return "leaves/requests/index";
    }

    @GetMapping("/create")
    public String create(Model ui) {
        List<EmployeeDto> employees = empSrv.all();
        ui.addAttribute("employees", employees);
        if (!ui.containsAttribute("leaveRequest")) {
            ui.addAttribute("leaveRequest", new LeaveFormRequest(null, null, null, null, null, null, null));
        }
        return "leaves/requests/create";
    }

    @PostMapping()
    public String store(@Valid @ModelAttribute("leaveRequest") LeaveFormRequest request, BindingResult result, RedirectAttributes redirect, Locale locale) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.leaveRequest", result);
            redirect.addFlashAttribute("leaveRequest", request);
            redirect.addFlashAttribute("fail", message.getMessage("fail", null, locale));
            return "redirect:/leaves/request/create";
        }
        lrs.store(request);
        redirect.addFlashAttribute("success", message.getMessage("success", null, locale));
        return "redirect:/leaves/request";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id,Model ui) {
        ApprovalInstance instance = appInstSrv.findByEntityId(id);
        ui.addAttribute("instance",instance);
        return "leaves/requests/show";
    }
}
