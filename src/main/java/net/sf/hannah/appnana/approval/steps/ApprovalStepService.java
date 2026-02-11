package net.sf.hannah.appnana.approval.steps;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.approval.flow.ApprovalFlowRepository;
import net.sf.hannah.appnana.model.ApprovalFlow;
import net.sf.hannah.appnana.model.ApprovalStep;

@Transactional(readOnly = true)
@Service
public class ApprovalStepService {

    private final ApprovalStepRepository appStepRepo;
    private final ApprovalFlowRepository appFlowRepo;

    public ApprovalStepService(ApprovalStepRepository appStepRepo, ApprovalFlowRepository appFlowRepo) {
        this.appStepRepo = appStepRepo;
        this.appFlowRepo = appFlowRepo;
    }

    @Transactional
    public void save(ApprovalStepRequest obj) {
        ApprovalStep as = new ApprovalStep();
        as.setFlow(appFlowRepo.getReferenceById(obj.flowId()));
        as.setStepOrder(obj.stepOrder());
        as.setApprovalType(obj.approvalType());
        as.setApprovalRef(obj.approvalRef());
        as.setDescription(obj.desc());
        appStepRepo.save(as);
    }

    public List<ApprovalStep> all() {
        return appStepRepo.findAll();
    }

    public List<ApprovalStepDto> findAll() {

        List<ApprovalStep> items = appStepRepo.findAll();
        return mapToDto(items);
    }

    public List<ApprovalStepDto> findAllByFlow(Long flowId) {
        ApprovalFlow flow = appFlowRepo.getReferenceById(flowId);
        List<ApprovalStep> items = appStepRepo.findByFlow(flow);
        return mapToDto(items);
    }

    private List<ApprovalStepDto> mapToDto(List<ApprovalStep> items) {
        return items.stream().map((a) -> new ApprovalStepDto(
                a.getFlow().getFlowName(),
                a.getStepOrder(),
                a.getDescription(),
                a.getApprovalType(),
                a.getApprovalRef()
        )
        ).toList();
    }
}
