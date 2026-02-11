package net.sf.hannah.appnana.departement;

import jakarta.validation.constraints.NotBlank;
import net.sf.hannah.appnana.model.Department;
import net.sf.hannah.appnana.validators.UniqueValue;

@UniqueValue(message = "Nama departemen sudah terdaftar pada sistem ini!", field = "name", entity = Department.class)
public record DepartmentDto(Long id,
        @NotBlank(message = "Nama departemen tidak boleh kosong!")
        String name,
        String desc) {

    public static DepartmentDto fromEntity(Department d) {
        return new DepartmentDto(d.getId(), d.getName(), d.getDesc());
    }
}
