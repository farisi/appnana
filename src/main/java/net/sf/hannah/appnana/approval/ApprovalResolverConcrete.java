package net.sf.hannah.appnana.approval;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.model.ApprovalInstance;
import net.sf.hannah.appnana.model.ApprovalStep;
import net.sf.hannah.appnana.model.Department;
import net.sf.hannah.appnana.model.Employee;

@Component
public class ApprovalResolverConcrete implements ApprovalResolver {

    private final EmployeeRepository employeeRepository;

    public ApprovalResolverConcrete(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;

    }

    @Override
    public Set<Long> resolve(ApprovalStep step,
            ApprovalInstance instance) {

        return switch (step.getApprovalType()) {
            case USER ->
                resolveUser(step);

            case POSITION ->
                resolveByPosition(step);

            case DIVISION_HEAD ->
                resolveDivisionHead(instance);

            default ->
                throw new IllegalStateException("Unsupported approval type");
        };

    }

    private Set<Long> resolveUser(ApprovalStep step) {
        return Set.of(step.getApprovalRef());
    }

    private Set<Long> resolveByPosition(ApprovalStep step) {
        Long positionId = step.getApprovalRef();

        return employeeRepository
                .findByPositionId(positionId)
                .stream()
                .map(Employee::getId)
                .collect(Collectors.toSet());
    }

    private Set<Long> resolveDivisionHead(ApprovalInstance instance) {
        Employee applicant = instance.getApplicant();

        Department department = applicant.getDepartment();
        if (department == null || department.getHeadDeparment() == null) {
            throw new IllegalStateException("Department head not defined");
        }

        return Set.of(department.getHeadDeparment().getId());
    }

}
