package net.sf.hannah.appnana.approval;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.stereotype.Component;

import net.sf.hannah.appnana.approval.delegation.ApprovalDelegationRepository;

@Component
public class DelegationResolverConcrete implements DelegationResolver {

    private final ApprovalDelegationRepository delegationRepository;

    public DelegationResolverConcrete(ApprovalDelegationRepository delegationRepository) {
        this.delegationRepository = delegationRepository;
    }

    @Override
    public boolean isDelegate(Long employeeId, Set<Long> approverIds) {
        LocalDate today = LocalDate.now();
        return delegationRepository.existsByApproverIdInAndDelegateIdAndIsActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                approverIds,
                employeeId,
                today,
                today
        );
    }
}
