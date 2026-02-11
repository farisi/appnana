package net.sf.hannah.appnana.inbox;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.approval.instances.ApprovalInstanceRepository;
import net.sf.hannah.appnana.approval.services.ApprovalPolicy;
import net.sf.hannah.appnana.approval.steps.ApprovalStepRepository;
import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.model.ApprovalInstance;
import net.sf.hannah.appnana.model.ApprovalStep;
import net.sf.hannah.appnana.model.Employee;

@Service
@Transactional(readOnly = true)
public class ApprovalInboxService {

    private final ApprovalInstanceRepository instanceRepository;
    private final ApprovalStepRepository stepRepository;
    private final ApprovalPolicy approvalPolicy;
    private final EmployeeRepository employeeRepo;

    public ApprovalInboxService(
            ApprovalInstanceRepository instanceRepository,
            ApprovalStepRepository stepRepository,
            ApprovalPolicy approvalPolicy,
            EmployeeRepository employeeRepo
    ) {
        this.instanceRepository = instanceRepository;
        this.stepRepository = stepRepository;
        this.approvalPolicy = approvalPolicy;
        this.employeeRepo = employeeRepo;
    }

    public List<ApprovalInstance> getPendingApprovalsFor(Long userId) {
        Employee approver = employeeRepo.findByUserId(userId).orElseThrow(() -> new RuntimeException("pegawai tidak ditemukan"));
        List<ApprovalInstance> candidates
                = instanceRepository.findPendingSteps();
        System.out.println("jumlah candidates " + candidates.size());

        return candidates.stream()
                .filter(instance -> {
                    ApprovalStep step = stepRepository
                            .findByFlowIdAndStepOrder(
                                    instance.getFlow().getId(),
                                    instance.getCurrentStep()
                            )
                            .orElseThrow(() -> new RuntimeException("Tidak ditemukan step ini"));

                    return approvalPolicy
                            .canApprove(instance, step, approver);
                })
                .toList();
    }
}
