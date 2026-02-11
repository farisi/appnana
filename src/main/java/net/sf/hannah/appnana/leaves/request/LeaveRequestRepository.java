package net.sf.hannah.appnana.leaves.request;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import net.sf.hannah.appnana.model.LeaveRequest;


public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    public Page<LeaveRequest> findByEmployeeEmail(String email, Pageable page);
}
