package net.sf.hannah.appnana.approval.steps;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import net.sf.hannah.appnana.etc.ApprovalType;

public record ApprovalStepRequest(Long flowId,
        @Min(value = 1, message = "Masukan angka minimal 1")
        Integer stepOrder,
        @NotNull(message = "Approval tipe tidak boleh kosong!")
        ApprovalType approvalType,
        Long approvalRef,
        String desc) {

}
