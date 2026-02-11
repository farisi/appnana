package net.sf.hannah.appnana.approval;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import net.sf.hannah.appnana.auth.CustomUserDetails;

@Controller
@RequestMapping("/approval/{id}/details")
public class ApprovalDetailController {

    private final ApprovalDetailService approvalDetailSrv;

    public ApprovalDetailController(ApprovalDetailService approvalDetailSrv) {
        this.approvalDetailSrv = approvalDetailSrv;
    }

    @GetMapping()
    public String detail(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails user,
            Model ui
    ) {
        ApprovalDetailDTO dto = approvalDetailSrv.load(id, user);
        ui.addAttribute("approval", dto);
        return "approvals/detail";
    }
}
