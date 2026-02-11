package net.sf.hannah.appnana.contracts;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import net.sf.hannah.appnana.etc.ContractType;

public record ContractRequest(
        Long id,
        Long employeeId,
        @NotNull(message = "Jenis Kotrak harus dipilih")
        ContractType ct,
        @NotNull(message = "Mulai tidak boleh kosong!")
        LocalDate startDate,
        @NotNull(message = "Sampai tidak boleh kosong!")
        LocalDate endDate, @Min(message = "Gaji tidak boleh di bawah 3000000", value = 3000000)
        @NotNull(message = "Gaji tidak boleh kosong!")
        Double salary) {

}
