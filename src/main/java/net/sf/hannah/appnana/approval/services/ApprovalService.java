package net.sf.hannah.appnana.approval.services;

import java.util.Set;

import net.sf.hannah.appnana.etc.ApprovalAction;
import net.sf.hannah.appnana.etc.ApprovalStatus;
import net.sf.hannah.appnana.model.ApprovalStep;

public interface ApprovalService {

    /**
     * Melakukan aksi approval (APPROVE / REJECT)
     */
    void performAction(
            Long instanceId,
            Long actorEmployeeId,
            ApprovalAction action,
            String note
    );

    /**
     * Mengecek apakah employee boleh melakukan approval Digunakan untuk UI
     * (show/hide button)
     */
    boolean canApprove(
            Long instanceId,
            Long actorEmployeeId
    );

    /**
     * Mengambil daftar approver logis untuk step aktif (untuk audit / debugging
     * / UI info)
     */
    Set<Long> getAssignedApprovers(
            Long instanceId
    );

    /**
     * Mengambil step aktif saat ini
     */
    ApprovalStep getCurrentStep(
            Long instanceId
    );

    /**
     * Mengambil status approval instance
     */
    ApprovalStatus getStatus(
            Long instanceId
    );
}
