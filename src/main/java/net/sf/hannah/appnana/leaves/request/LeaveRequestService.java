package net.sf.hannah.appnana.leaves.request;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LeaveRequestService {

    public void store(LeaveFormRequest req);

    public LeaveRequestDto findById(Long id);

    public Page<LeaveRequestDto> all(Pageable page);

    public Page<LeaveRequestDto> findByEmail(String email, Pageable page);
}
