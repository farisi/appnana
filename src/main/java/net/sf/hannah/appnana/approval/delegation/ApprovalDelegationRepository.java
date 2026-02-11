package net.sf.hannah.appnana.approval.delegation;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.model.ApprovalDelegate;

public interface ApprovalDelegationRepository extends JpaRepository<ApprovalDelegate, Long> {

    boolean existsByApproverIdInAndDelegateIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Set<Long> approverIds,
            Long delegateId,
            LocalDate startDate,
            LocalDate endDate
    );

    public Optional<ApprovalDelegate>
            findByApproverIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long approverId, LocalDate now, LocalDate now0);

}
