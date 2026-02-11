package net.sf.hannah.appnana.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.SelectorType;

@Entity
@Table(name = "approval_flows")
public class ApprovalFlow extends LargeEntity {

    @Column(nullable = false, unique = true)
    private String flowName;

    @Column(nullable = false)
    private String entityType; // contoh: "LEAVE_REQUEST", "REIMBURSEMENT"

    @Enumerated(EnumType.STRING)
    @Column(name = "selector_type")
    private SelectorType selector;

    @Column(name = "selector_ref")
    private Long selectorRef;

    private String description;

    @OneToMany(mappedBy = "flow", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stepOrder ASC")
    private List<ApprovalStep> steps;

    // Getter & Setter
    public String getFlowName() {
        return flowName;
    }

    public void setFlowName(String flowName) {
        this.flowName = flowName;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ApprovalStep> getSteps() {
        return steps;
    }

    public void setSteps(List<ApprovalStep> steps) {
        this.steps = steps;
    }

    public SelectorType getSelector() {
        return selector;
    }

    public void setSelector(SelectorType selector) {
        this.selector = selector;
    }

    public Long getSelectorRef() {
        return selectorRef;
    }

    public void setSelectorRef(Long selectorRef) {
        this.selectorRef = selectorRef;
    }
}
