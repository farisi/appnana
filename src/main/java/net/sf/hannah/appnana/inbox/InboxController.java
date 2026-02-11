package net.sf.hannah.appnana.inbox;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import net.sf.hannah.appnana.auth.CustomUserDetails;
import net.sf.hannah.appnana.model.ApprovalInstance;

@Controller
@RequestMapping("/inbox")
public class InboxController {

    private final ApprovalInboxService approvalInboxService;

    public InboxController(ApprovalInboxService approvalInboxService) {
        this.approvalInboxService = approvalInboxService;
    }

    @GetMapping("")
    public String index(Model ui, @AuthenticationPrincipal CustomUserDetails user) {
        List<ApprovalInstance> items = approvalInboxService.getPendingApprovalsFor(user.getId());
        System.out.println("jumlah items " + items.size());
        ui.addAttribute("amount", items.size());
        ui.addAttribute("items", items);
        return "inbox/index";
    }

}
