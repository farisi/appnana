package net.sf.hannah.appnana.approval.steps;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import net.sf.hannah.appnana.model.ApprovalFlow;
import net.sf.hannah.appnana.model.ApprovalStep;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {

    Integer countByFlowId(Long flowId);

    Optional<ApprovalStep> findByFlowIdAndStepOrder(Long t, Integer i);

    List<ApprovalStep> findByFlow(ApprovalFlow flow);

    Optional<ApprovalStep> findByFlowIdAndStepOrder(Long flowId, int stepOrder);


    @Query("""
        select max(s.stepOrder)
        from ApprovalStep s
        where s.flow.id = :flowId
    """)
    Integer findMaxStepOrder(@Param("flowId") Long flowId);

}
