package net.sf.hannah.appnana.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.ApprovalAction;

@Entity
@Table(name = "approval_histories")
public class ApprovalHistory extends LargeEntity {

    // Relasi ke instance cuti (approval_instance)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instance_id", nullable = false)
    private ApprovalInstance instance;

    // Step urutan ke berapa (misal 1 = atasan langsung, 2 = HR, dst)
    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    // Siapa approver seharusnya di step ini
    @Column(name = "assigned_approver_id", nullable = false)
    private Long assignedApproverId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actual_approver_id", nullable = false)
    private Employee actualApprover;

    public Employee getActualApprover() {
        return actualApprover;
    }

    public void setActualApprover(Employee actualApprover) {
        this.actualApprover = actualApprover;
    }

    // Aksi yang dilakukan: APPROVED / REJECTED
    @Enumerated(EnumType.STRING)
    @Column(name = "action", length = 20, nullable = false)
    private ApprovalAction action;

    // Catatan tambahan (alasan, komentar, dsb)
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    // Optional: kalau kamu mau tampilkan berapa lama approval diambil
    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    // Getter & Setter
    public ApprovalInstance getInstance() {
        return instance;
    }

    public void setInstance(ApprovalInstance instance) {
        this.instance = instance;
    }

    public Integer getStepOrder() {
        return stepOrder;
    }

    public void setStepOrder(Integer stepOrder) {
        this.stepOrder = stepOrder;
    }

    public Long getAssignedApproverId() {
        return assignedApproverId;
    }

    public void setAssignedApproverId(Long assignedApproverId) {
        this.assignedApproverId = assignedApproverId;
    }

    public ApprovalAction getAction() {
        return action;
    }

    public void setAction(ApprovalAction action) {
        this.action = action;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }

}
