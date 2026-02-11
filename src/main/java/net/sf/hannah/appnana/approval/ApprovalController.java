package net.sf.hannah.appnana.approval;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import net.sf.hannah.appnana.approval.flow.ApprovalHistoryRepository;
import net.sf.hannah.appnana.approval.instances.ApprovalInstanceService;
import net.sf.hannah.appnana.model.ApprovalHistory;
import net.sf.hannah.appnana.model.ApprovalInstance;

@Controller
@RequestMapping("/approval")
public class ApprovalController {

    private final ApprovalInstanceService instanceRepository;
    private final ApprovalHistoryRepository historyRepository;

    public ApprovalController(
            ApprovalInstanceService instanceRepository,
            ApprovalHistoryRepository historyRepository
    ) {
        this.instanceRepository = instanceRepository;
        this.historyRepository = historyRepository;

    }

    @GetMapping("/{id}")
    public String viewApprovalInstance(@PathVariable("id") Long id, Model model) {
        ApprovalInstance instance = instanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Approval instance not found"));

        List<ApprovalHistory> histories = historyRepository.findByInstanceIdOrderByStepOrderAsc(id);

        model.addAttribute("instance", instance);
        model.addAttribute("histories", histories);

        return "leaves/approval/view"; // Thymeleaf template: templates/approval/view.html
    }

}
