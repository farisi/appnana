package net.sf.hannah.appnana.approval.action;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.approval.flow.ApprovalHistoryRepository;
import net.sf.hannah.appnana.approval.instances.ApprovalInstanceRepository;
import net.sf.hannah.appnana.approval.services.ApprovalPolicy;
import net.sf.hannah.appnana.approval.steps.ApprovalStepRepository;
import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.etc.ApprovalAction;
import net.sf.hannah.appnana.etc.ApprovalStatus;
import net.sf.hannah.appnana.etc.ApprovalType;
import net.sf.hannah.appnana.leaves.request.LeaveRequestRepository;
import net.sf.hannah.appnana.model.ApprovalHistory;
import net.sf.hannah.appnana.model.ApprovalInstance;
import net.sf.hannah.appnana.model.ApprovalStep;
import net.sf.hannah.appnana.model.Employee;
import net.sf.hannah.appnana.model.LeaveRequest;

@Service
@Transactional
public class ApprovalActionService {

    private final ApprovalInstanceRepository instanceRepository;
    private final ApprovalStepRepository stepRepository;
    private final ApprovalHistoryRepository historyRepository;
    private final ApprovalPolicy approvalPolicy;
    private final EmployeeRepository employeeRepo;
    private final LeaveRequestRepository leaveRequestRepo;

    public ApprovalActionService(
            ApprovalInstanceRepository instanceRepository,
            ApprovalStepRepository stepRepository,
            ApprovalHistoryRepository historyRepository,
            ApprovalPolicy approvalPolicy,
            EmployeeRepository employeeRepo,
            LeaveRequestRepository leaveRequestRepo
    ) {
        this.instanceRepository = instanceRepository;
        this.stepRepository = stepRepository;
        this.historyRepository = historyRepository;
        this.approvalPolicy = approvalPolicy;
        this.employeeRepo = employeeRepo;
        this.leaveRequestRepo = leaveRequestRepo;
    }

    @Transactional
    public void approve(Long instanceId, Long userId, String note) {
        handleAction(instanceId, userId, ApprovalAction.APPROVED, note);
    }

    @Transactional
    public void reject(Long instanceId, Long userId, String note) {
        handleAction(instanceId, userId, ApprovalAction.REJECTED, note);
    }

    private void handleAction(
            Long instanceId,
            Long userId,
            ApprovalAction action,
            String note
    ) {
        ApprovalInstance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("Approval instance not found"));

        int stepOrder = instance.getCurrentStep();

        ApprovalStep step = stepRepository
                .findByFlowIdAndStepOrder(instance.getFlow().getId(), stepOrder)
                .orElseThrow();

        Employee approver = employeeRepo.findByUserId(userId).orElseThrow(() -> new RuntimeException("pegawai tidak ditemukan"));

        // 🔐 Authorization (INI WAJIB)
        if (!approvalPolicy.canApprove(instance, step, approver)) {
            throw new SecurityException("User not allowed to act");
        }
        Long assignedApprovedId = resolveAssignedApprover(instance, step);
        // 1️⃣ Simpan history
        ApprovalHistory history = new ApprovalHistory();
        history.setInstance(instance);
        history.setStepOrder(stepOrder);
        history.setAssignedApproverId(assignedApprovedId);
        history.setActualApprover(approver);
        history.setAction(action);
        history.setNote(note);
        history.setRespondedAt(LocalDateTime.now());

        historyRepository.save(history);

        // 2️⃣ Update instance
        if (action == ApprovalAction.APPROVED) {
            advanceStep(instance, step);
        } else {
            rejectInstance(instance);
        }

        instanceRepository.save(instance);
    }

    private void advanceStep(ApprovalInstance instance, ApprovalStep step) {
        Integer maxStep = stepRepository.findMaxStepOrder(
                instance.getFlow().getId()
        );
        boolean isLastStep = step.getStepOrder().equals(maxStep); // atau hitung via repo

        if (isLastStep) {
            instance.setStatus(ApprovalStatus.APPROVED);
            updateStatusRequest(instance, ApprovalStatus.APPROVED);

        } else {
            instance.setStatus(ApprovalStatus.IN_PROGRESS);
            updateStatusRequest(instance, ApprovalStatus.REJECTED);
        }
    }

    private void rejectInstance(ApprovalInstance instance) {
        instance.setStatus(ApprovalStatus.REJECTED);
    }

    private void updateStatusRequest(ApprovalInstance instance, ApprovalStatus approvalStatus) {
        String aet = instance.getEntityType();
        Long entityId = instance.getEntityId();

        switch (aet) {
            case "LEAVE" -> {
                LeaveRequest leaveRequest = leaveRequestRepo.findById(entityId)
                        .orElseThrow(() -> new RuntimeException("Leave request not found"));
                leaveRequest.setStatus(approvalStatus);
                leaveRequestRepo.save(leaveRequest);
            }
            default ->
                throw new RuntimeException("Entity type tidak dikenali: " + aet);
        }
    }

    private Long resolveAssignedApprover(
            ApprovalInstance instance,
            ApprovalStep step
    ) {
        ApprovalType type = step.getApprovalType();

        return switch (type) {
            case DIRECT_MANAGER ->
                employeeRepo.findDepartmentHeadIdByEmployeeId(instance.getApplicant().getId());

            case DIVISION_HEAD ->
                employeeRepo.findDepartmentHeadIdByEmployeeId(instance.getApplicant().getId());
            case POSITION -> {
                List<Employee> employees = employeeRepo.findByPositionId(step.getApprovalRef());
                yield employees.size() == 1 ? employees.get(0).getId() : null;
            }

            case USER ->
                step.getApprovalRef();
        };
    }
}
