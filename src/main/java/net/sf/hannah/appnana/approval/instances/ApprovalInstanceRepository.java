package net.sf.hannah.appnana.approval.instances;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import net.sf.hannah.appnana.etc.ApprovalType;
import net.sf.hannah.appnana.model.ApprovalInstance;

public interface ApprovalInstanceRepository extends JpaRepository<ApprovalInstance, Long> {

    @Query("""
    SELECT ai
    FROM ApprovalInstance ai
    WHERE ai.status = 'IN_PROGRESS'
      AND NOT EXISTS (
          SELECT 1 FROM ApprovalHistory ah
          WHERE ah.instance = ai
            AND ah.stepOrder = ai.currentStep
      )
""")
    List<ApprovalInstance> findPendingSteps();

    @Query("""
      SELECT ai
      FROM ApprovalInstance ai
      JOIN ApprovalStep st
        ON st.flow.id = ai.flow.id
      AND st.stepOrder = ai.currentStep
      WHERE ai.status = 'IN_PROGRESS'
        AND st.approvalType IN :types
        AND NOT EXISTS (
            SELECT 1 FROM ApprovalHistory ah
            WHERE ah.instance.id = ai.id
              AND ah.stepOrder = ai.currentStep
  )
""")
    List<ApprovalInstance> findPendingByApprovalTypes(
            @Param("types") Set<ApprovalType> types
    );

    ApprovalInstance findByEntityId(Long id);

}
