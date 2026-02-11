package net.sf.hannah.appnana.approval.flow;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.model.ApprovalHistory;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {

    List<ApprovalHistory> findByInstanceIdOrderByCreatedAtAsc(Long id);

    List<ApprovalHistory> findByInstanceIdOrderByStepOrderAsc(Long id);

    boolean existsByInstanceIdAndStepOrder(Long instanceId, Integer currentStep);
}
