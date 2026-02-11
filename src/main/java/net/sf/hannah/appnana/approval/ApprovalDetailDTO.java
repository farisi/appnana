package net.sf.hannah.appnana.approval;

import java.util.List;

import net.sf.hannah.appnana.approval.instances.ApprovalPayload;
import net.sf.hannah.appnana.model.ApprovalHistory;
import net.sf.hannah.appnana.model.ApprovalInstance;

public record ApprovalDetailDTO(ApprovalInstance instance,
        ApprovalPayload payload,
        List<ApprovalHistory> histories,
        boolean capability) {

}
