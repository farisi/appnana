package net.sf.hannah.appnana.approval.steps;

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

@Controller
@RequestMapping("/settings/approval/flow/{id}/steps")
public class ApprovalStepController {

    private final ApprovalStepService appStepSrv;

    public ApprovalStepController(ApprovalStepService appStepSrv) {
        this.appStepSrv = appStepSrv;

    }

    @GetMapping("")
    public String index(@PathVariable("id") Long flowId, Model ui) {
        ui.addAttribute("flowId", flowId);
        ui.addAttribute("items", appStepSrv.findAllByFlow(flowId));
        return "approvals/steps/index";
    }

    @GetMapping("/create")
    public String create(@PathVariable("id") Long flowId, Model ui) {

        ui.addAttribute("flowId", flowId);
        if (!ui.containsAttribute("approvalStep")) {

            ui.addAttribute("approvalStep", new ApprovalStepRequest(flowId, 0, null, null, null));
        }
        return "approvals/steps/create";
    }

    @PostMapping("")
    public String store(@PathVariable("id") Long flowId, @Valid @ModelAttribute("approvalStep") ApprovalStepRequest item, BindingResult valid, RedirectAttributes redirect) {
        if (valid.hasErrors()) {
            valid.getAllErrors().stream().forEach((c) -> {
                System.out.println("field = " + c.getObjectName() + " message : " + c.getDefaultMessage());
            });
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.approvalStep", valid);
            redirect.addFlashAttribute("approvalStep", item);
            redirect.addFlashAttribute("fail", "Gagal menambahkan akun!");
            return "redirect:/settings/approval/flows/" + flowId + "/steps/create";
        }
        appStepSrv.save(item);
        redirect.addFlashAttribute("success", "Berhasil menyimpan data!");
        return "redirect:/settings/approval/flow/" + flowId + "/steps";
    }

}
