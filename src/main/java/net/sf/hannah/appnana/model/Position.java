package net.sf.hannah.appnana.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import net.sf.hannah.appnana.etc.PositionLevel;

@Entity
@Table(name = "positions")
public final class Position extends LargeEntity {

    @Column(unique = true, length = 40)
    private String name;

    @Enumerated(EnumType.STRING)
    private PositionLevel positionLevel;

    @Column(name = "description")
    private String desc;

    public Position() {
    }

    public Position(Long id, PositionLevel positionLevel, String name, String description) {
        setName(name);
        setPositionLevel(positionLevel);
        setDesc(desc);
        setId(id);
    }

    public Position(PositionLevel positionLevel, String name, String desc) {
        setName(name);
        setPositionLevel(positionLevel);
        setDesc(desc);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public PositionLevel getPositionLevel() {
        return positionLevel;
    }

    public void setPositionLevel(PositionLevel positionLevel) {
        this.positionLevel = positionLevel;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Position{");
        sb.append("id=").append(getId());
        sb.append(", name=").append(name);
        sb.append(", createdAt=").append(getCreatedAt());
        sb.append(", updatedAt=").append(getUpdatedAt());
        sb.append('}');
        return sb.toString();
    }

}
