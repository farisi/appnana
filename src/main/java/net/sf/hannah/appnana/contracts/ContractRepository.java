package net.sf.hannah.appnana.contracts;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.model.Contract;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    List<Contract> findByEmployeeId(Long id);
}
