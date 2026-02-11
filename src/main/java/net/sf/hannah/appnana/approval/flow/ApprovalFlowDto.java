package net.sf.hannah.appnana.approval.flow;

import java.util.List;

import net.sf.hannah.appnana.model.ApprovalFlow;
import net.sf.hannah.appnana.model.ApprovalStep;

public record ApprovalFlowDto(Long id, String flowName, String entityType, List<ApprovalStep> steps) {

    public static ApprovalFlowDto fromEntity(ApprovalFlow flow) {
        return new ApprovalFlowDto(flow.getId(), flow.getFlowName(), flow.getEntityType(), flow.getSteps());
    }
}
