package net.sf.hannah.appnana.approval;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.approval.flow.ApprovalHistoryRepository;
import net.sf.hannah.appnana.approval.instances.ApprovalInstanceRepository;
import net.sf.hannah.appnana.approval.instances.ApprovalPayload;
import net.sf.hannah.appnana.approval.instances.LeaveApprovalPayload;
import net.sf.hannah.appnana.approval.services.ApprovalPolicy;
import net.sf.hannah.appnana.approval.steps.ApprovalStepRepository;
import net.sf.hannah.appnana.auth.CustomUserDetails;
import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.leaves.request.LeaveRequestRepository;
import net.sf.hannah.appnana.model.ApprovalHistory;
import net.sf.hannah.appnana.model.ApprovalInstance;
import net.sf.hannah.appnana.model.ApprovalStep;
import net.sf.hannah.appnana.model.Employee;

@Service
public class ApprovalDetailService {

    private final ApprovalInstanceRepository instanceRepository;
    private final LeaveRequestRepository leaveRequestRepo;
    private final ApprovalHistoryRepository historyRepo;
    private final ApprovalPolicy approvalPolicy;
    private final ApprovalStepRepository stepRepository;
    private final EmployeeRepository employeeRepo;

    public ApprovalDetailService(ApprovalInstanceRepository instanceRepository,
            LeaveRequestRepository leaveRequestRepo,
            ApprovalHistoryRepository historyRepo,
            ApprovalPolicy approvalPolicy,
            ApprovalStepRepository stepRepository,
            EmployeeRepository employeeRepo
    ) {
        this.instanceRepository = instanceRepository;
        this.leaveRequestRepo = leaveRequestRepo;
        this.historyRepo = historyRepo;
        this.approvalPolicy = approvalPolicy;
        this.stepRepository = stepRepository;
        this.employeeRepo = employeeRepo;
    }

    @Transactional(readOnly = true)
    public ApprovalDetailDTO load(Long instanceId, CustomUserDetails user) {

        Employee approver = employeeRepo.findByUserId(user.getId()).orElseThrow(() -> new RuntimeException("pegawai tidak ditemukan"));

        ApprovalInstance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException(""));

        int stepOrder = instance.getCurrentStep();

        ApprovalStep step
                = stepRepository.findByFlowIdAndStepOrder(
                        instance.getFlow().getId(),
                        stepOrder
                ).orElseThrow();

        ApprovalPayload payload = switch (instance.getEntityType()) {
            case "LEAVE" ->
                new LeaveApprovalPayload(
                leaveRequestRepo.findById(instance.getEntityId()).orElseThrow()
                );
            case "OVERTIME" ->
                new LeaveApprovalPayload(
                leaveRequestRepo.findById(instance.getEntityId()).orElseThrow()
                );
            case "REIMBURSEMENT" ->
                new LeaveApprovalPayload(
                leaveRequestRepo.findById(instance.getEntityId()).orElseThrow()
                );
            case "ATTENDANCE_CORRECTION" ->
                new LeaveApprovalPayload(
                leaveRequestRepo.findById(instance.getEntityId()).orElseThrow()
                );
            default ->
                throw new RuntimeException(" Entity tipe tidak dikenali!");

        };

        List<ApprovalHistory> histories = historyRepo.findByInstanceIdOrderByStepOrderAsc(instanceId);

        return new ApprovalDetailDTO(
                instance,
                payload,
                histories,
                approvalPolicy.canApprove(instance, step, approver)
        );
    }
}
