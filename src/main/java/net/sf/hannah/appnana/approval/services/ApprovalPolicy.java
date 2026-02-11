package net.sf.hannah.appnana.approval.services;

import net.sf.hannah.appnana.model.ApprovalInstance;
import net.sf.hannah.appnana.model.ApprovalStep;
import net.sf.hannah.appnana.model.Employee;

public interface ApprovalPolicy {

    boolean canApprove(ApprovalInstance instance, ApprovalStep step, Employee subject);

    Long resolveAssignedApprover(
            ApprovalStep step,
            ApprovalInstance instance
    );
}
