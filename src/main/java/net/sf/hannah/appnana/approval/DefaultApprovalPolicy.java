package net.sf.hannah.appnana.approval;

import java.util.Set;

import org.springframework.stereotype.Component;

import net.sf.hannah.appnana.approval.services.ApprovalPolicy;
import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.etc.ApprovalType;
import net.sf.hannah.appnana.model.ApprovalFlow;
import net.sf.hannah.appnana.model.ApprovalInstance;
import net.sf.hannah.appnana.model.ApprovalStep;
import net.sf.hannah.appnana.model.Employee;

@Component
public class DefaultApprovalPolicy implements ApprovalPolicy {

    private final ApprovalResolver approvalResolver;
    private final DelegationResolver delegationResolver;
    private final EmployeeRepository employeeRepository;

    public DefaultApprovalPolicy(ApprovalResolver approvalResolver,
            DelegationResolver delegationResolver,
            EmployeeRepository employeeRepository) {
        this.approvalResolver = approvalResolver;
        this.delegationResolver = delegationResolver;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public boolean canApprove(
            ApprovalInstance instance,
            ApprovalStep step,
            Employee subject
    ) {

        ApprovalFlow flow = instance.getFlow();

        if (!matchSelector(flow, subject)) {
            return false;
        }

        return matchStepRule(step, instance, subject);
    }

    @Override
    public Long resolveAssignedApprover(
            ApprovalStep step,
            ApprovalInstance instance
    ) {

        Set<Long> approvers
                = approvalResolver.resolve(step, instance);

        if (approvers.isEmpty()) {
            throw new IllegalStateException(
                    "No approver resolved for step " + step.getStepOrder()
            );
        }

        /*
         * Deterministic:
         * - ambil satu sebagai "assigned"
         * - actual approver dicatat terpisah
         */
        return approvers.iterator().next();
    }

    private boolean matchSelector(ApprovalFlow flow, Employee approver) {
        if (flow.getSelector() == null) {
            return true; // global flow
        }

        return switch (flow.getSelector()) {
            case POSITION ->
                approver.getPosition().getId()
                .equals(flow.getSelectorRef());

            case DEPARTMENT ->
                approver.getDepartment().getId()
                .equals(flow.getSelectorRef());

            case EMPLOYEE ->
                approver.getId()
                .equals(flow.getSelectorRef());
        };
    }

    private boolean matchStepRule(
            ApprovalStep step,
            ApprovalInstance instance,
            Employee approver
    ) {
        ApprovalType type = step.getApprovalType();

        return switch (type) {
            case DIRECT_MANAGER ->
                approver.getId()
                .equals(employeeRepository.findDepartmentHeadIdByEmployeeId(instance.getApplicant().getId()));

            case DIVISION_HEAD ->
                approver.getId()
                .equals(employeeRepository.findDepartmentHeadIdByEmployeeId(instance.getApplicant().getId()));

            case POSITION ->
                approver.getPosition().getId()
                .equals(step.getApprovalRef());

            case USER ->
                approver.getId()
                .equals(step.getApprovalRef());
        };
    }

}
