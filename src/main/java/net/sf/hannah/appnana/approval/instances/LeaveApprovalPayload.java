package net.sf.hannah.appnana.approval.instances;

import net.sf.hannah.appnana.model.LeaveRequest;

public record LeaveApprovalPayload(LeaveRequest leaveRequest) implements ApprovalPayload {

}
