package net.sf.hannah.appnana.approval.instances;

public sealed interface ApprovalPayload permits LeaveApprovalPayload, OvertimeApprovalPayload {

    default String getPayloadType() {
        return this.getClass().getSimpleName();
    }
}
