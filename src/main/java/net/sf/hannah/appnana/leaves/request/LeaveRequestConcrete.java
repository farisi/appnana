package net.sf.hannah.appnana.leaves.request;

import java.time.temporal.ChronoUnit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.employees.EmployeeDto;
import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.etc.ApprovalStatus;
import net.sf.hannah.appnana.etc.AttendanceStatus;
import net.sf.hannah.appnana.model.Employee;
import net.sf.hannah.appnana.model.LeaveRequest;

@Service
@Transactional(readOnly = true)
public class LeaveRequestConcrete implements LeaveRequestService {

    private final LeaveRequestRepository lrrRepo;
    private final EmployeeRepository empRepo;

    public LeaveRequestConcrete(LeaveRequestRepository lrrRepo, EmployeeRepository empRepo) {
        this.lrrRepo = lrrRepo;
        this.empRepo = empRepo;
    }

    @Transactional
    @Override
    public void store(LeaveFormRequest req) {
        // TODO Auto-generated method stub
        LeaveRequest lv;
        if (req.id() == null) {
            lv = new LeaveRequest();
            lv.setStatus(ApprovalStatus.IN_PROGRESS);
        } else {
            lv = lrrRepo.findById(req.id()).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan"));
            lv.setStatus(req.approvalStatus());
        }
        Employee emp = empRepo.getReferenceById(req.employeeId());
        Long totalDays = ChronoUnit.DAYS.between(req.startDate(), req.endDate()) + 1;
        lv.setTotalDays(totalDays);
        lv.setEmployee(emp);
        lv.setStartDate(req.startDate());
        lv.setEndDate(req.endDate());
        lv.setLeaveType(AttendanceStatus.ANNUALL_LEAVE);

        lrrRepo.save(lv);
    }

    @Override
    public LeaveRequestDto findById(Long id) {
        LeaveRequest lr = lrrRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave Request tidak ditemukan: " + id));

        return new LeaveRequestDto(lr.getId(),
                EmployeeDto.fromEntity(lr.getEmployee()),
                lr.getStartDate(), lr.getEndDate(),
                lr.getTotalDays(),
                lr.getLeaveType(), lr.getStatus());
    }

    @Override
    public Page<LeaveRequestDto> all(Pageable page) {
        // TODO Auto-generated method stub
        return lrrRepo.findAll(page)
                .map(i -> new LeaveRequestDto(i.getId(),
                EmployeeDto.fromEntity(i.getEmployee()),
                i.getStartDate(), i.getEndDate(),
                i.getTotalDays(),
                AttendanceStatus.ANNUALL_LEAVE, i.getStatus()));
    }

    @Override
    public Page<LeaveRequestDto> findByEmail(String email, Pageable page) {
        return lrrRepo.findByEmployeeEmail(email, page)
                .map(i -> new LeaveRequestDto(i.getId(),
                EmployeeDto.fromEntity(i.getEmployee()),
                i.getStartDate(), i.getEndDate(),
                i.getTotalDays(),
                AttendanceStatus.ANNUALL_LEAVE, i.getStatus()));
    }

}
