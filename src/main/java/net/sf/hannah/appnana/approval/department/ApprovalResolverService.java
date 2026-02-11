package net.sf.hannah.appnana.approval.department;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import net.sf.hannah.appnana.approval.delegation.ApprovalDelegationRepository;
import net.sf.hannah.appnana.model.ApprovalDelegate;
import net.sf.hannah.appnana.model.DepartmentApprover;

@Service
public class ApprovalResolverService {

    private final DepartmentApproverRepository approverRepository;
    private final ApprovalDelegationRepository delegateRepository;

    public ApprovalResolverService(DepartmentApproverRepository approverRepository,
            ApprovalDelegationRepository delegateRepository) {
        this.approverRepository = approverRepository;
        this.delegateRepository = delegateRepository;
    }

    /**
     * Mengambil approver aktif untuk department dan level tertentu, otomatis
     * mengganti dengan delegate bila tersedia.
     */
    public Long resolveApprover(Long departmentId, Integer level) {
        List<DepartmentApprover> approvers
                = approverRepository.findByDepartmentIdAndIsActiveTrueOrderByLevelAsc(departmentId);

        if (approvers.isEmpty() || approvers.size() < level) {
            return null;
        }

        DepartmentApprover targetApprover = approvers.get(level - 1);
        Long approverId = targetApprover.getEmployeeId();

        // Cek apakah ada delegate aktif
        return delegateRepository
                .findByApproverIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        approverId, LocalDate.now(), LocalDate.now())
                .map(ApprovalDelegate::getDelegateId)
                .orElse(approverId);
    }
}
