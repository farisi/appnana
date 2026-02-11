package net.sf.hannah.appnana.contracts;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ContractService {

    public ContractDto save(ContractRequest req);

    public ContractRequest findById(Long id);

    public ContractDto getById(Long id);

    public Page<ContractDto> all(Pageable page);

    public void destroy(Long id);

    public List<ContractDto> contractEmployeeId(Long empoloyeeId);
}
