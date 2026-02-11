package net.sf.hannah.appnana.positions;

import jakarta.validation.constraints.NotBlank;
import net.sf.hannah.appnana.etc.PositionLevel;
import net.sf.hannah.appnana.model.Position;
import net.sf.hannah.appnana.validators.UniqueValue;

@UniqueValue(message = "Nama posisi ditemukan pada sistem ini", field = "name", entity = Position.class)
public record PositionDto(Long id,
        PositionLevel positionLevel,
        @NotBlank(message = "Nama tidak boleh kosong!")
        String name, String description) {

    public static PositionDto fromEntity(Position p) {
        return new PositionDto(p.getId(), p.getPositionLevel(), p.getName(), p.getDesc());
    }

    public static Position toEntity(PositionDto p) {
        return new Position(p.id(), p.positionLevel(), p.name(), p.description());
    }
}
