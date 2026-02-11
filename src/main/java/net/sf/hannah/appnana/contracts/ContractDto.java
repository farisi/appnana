package net.sf.hannah.appnana.contracts;

import java.time.LocalDate;

import net.sf.hannah.appnana.etc.ContractType;

public record ContractDto(Long id, Long employeeId, ContractType ct, LocalDate startDate, LocalDate endDate, Double salary) {

}
