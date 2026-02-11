package net.sf.hannah.appnana.approval.action;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import net.sf.hannah.appnana.auth.CustomUserDetails;
import net.sf.hannah.appnana.etc.ApprovalAction;

@Controller
@RequestMapping("/approval")
public class ApprovalActionController {

    private final ApprovalActionService actionService;

    public ApprovalActionController(ApprovalActionService actionService) {
        this.actionService = actionService;
    }

    @GetMapping()
    public String index(@PageableDefault(size = 0, page = 0) Pageable page, Model ui) {
        return "approvals/index";
    }

    @PostMapping("/{id}/action")
    public String act(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam ApprovalAction action,
            @RequestParam(required = false) String note,
            RedirectAttributes redirectAttributes
    ) {
        if (action == ApprovalAction.APPROVED) {
            actionService.approve(id, user.getId(), note);
        } else if (action == ApprovalAction.REJECTED) {

            if (note.length() < 10) {
                redirectAttributes.addFlashAttribute("error", "Catatan harus minimal 10 karakter");
                return "redirect:/approval/{id}/details";
            }
            actionService.reject(id, user.getId(), note);
        }
        return "redirect:/inbox";
    }
}
