package net.sf.hannah.appnana.leaves.request;

import java.time.LocalDate;

import net.sf.hannah.appnana.employees.EmployeeDto;
import net.sf.hannah.appnana.etc.ApprovalStatus;
import net.sf.hannah.appnana.etc.AttendanceStatus;

public record LeaveRequestDto(Long id, EmployeeDto employee, LocalDate startDate, LocalDate endDate, Long totalDays, AttendanceStatus attendanceStatus, ApprovalStatus approvalStatus) {

}
