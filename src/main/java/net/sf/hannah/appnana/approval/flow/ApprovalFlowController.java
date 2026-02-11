package net.sf.hannah.appnana.approval.flow;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import net.sf.hannah.appnana.model.ApprovalFlow;

@RequestMapping("/settings/approval/flow")
@Controller
public class ApprovalFlowController {

    private final ApprovalFlowService afSrv;

    public ApprovalFlowController(ApprovalFlowService afSrv) {
        this.afSrv = afSrv;
    }

    @GetMapping()
    public String index(Model ui) {
        List<ApprovalFlow> items = afSrv.all();
        ui.addAttribute("items", items);
        return "approvals/flows/index";
    }

    @GetMapping("/create")
    public String create(Model ui) {
        ui.addAttribute("approvalFlow", new ApprovalFlow());
        return "approvals/flows/create";
    }

    @PostMapping("")
    public String store(@ModelAttribute ApprovalFlow approvalFlow, RedirectAttributes redirect) {
        afSrv.save(approvalFlow);
        return "redirect:/settings/approval/flow";
    }
}
