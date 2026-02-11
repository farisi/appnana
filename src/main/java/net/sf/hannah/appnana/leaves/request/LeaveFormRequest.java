package net.sf.hannah.appnana.leaves.request;

import java.time.LocalDate;

import net.sf.hannah.appnana.etc.ApprovalStatus;
import net.sf.hannah.appnana.etc.AttendanceStatus;

public record LeaveFormRequest(Long id, Long employeeId, LocalDate startDate, LocalDate endDate, Short totalDays, AttendanceStatus attendanceStatus, ApprovalStatus approvalStatus) {

}
