package net.sf.hannah.appnana.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.ApprovalStatus;

@Entity
@Table(name = "approval_instances")
public class ApprovalInstance extends LargeEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flow_id", nullable = false)
    private ApprovalFlow flow;

    @Column(nullable = false)
    private Long entityId; // ID entitas yang di-approve, misal LeaveRequest.id

    @Column(name = "entity_type")
    private String entityType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id")
    private Employee applicant;

    @Column(nullable = false)
    private Integer currentStep; // tahap sekarang

    @Enumerated(EnumType.STRING)
    private ApprovalStatus status; // IN_PROGRESS, APPROVED, REJECTED

    @OneToMany
    private List<ApprovalHistory> histories;

    // Getter & Setter
    public ApprovalFlow getFlow() {
        return flow;
    }

    public void setFlow(ApprovalFlow flow) {
        this.flow = flow;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public Integer getCurrentStep() {
        return currentStep;
    }

    public void setCurrentStep(Integer currentStep) {
        this.currentStep = currentStep;
    }

    public ApprovalStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalStatus status) {
        this.status = status;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Employee getApplicant() {
        return applicant;
    }

    public void setApplicant(Employee applicant) {
        this.applicant = applicant;
    }

    public List<ApprovalHistory> getHistories() {
        return histories;
    }

    public void setHistories(List<ApprovalHistory> histories) {
        this.histories = histories;
    }
}
