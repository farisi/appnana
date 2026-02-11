package net.sf.hannah.appnana.approval.steps;

import net.sf.hannah.appnana.etc.ApprovalType;

public record ApprovalStepDto(String flowName, Integer stepOrder, String desc, ApprovalType approvalType, Long approvalRef) {

}
