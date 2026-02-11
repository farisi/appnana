package net.sf.hannah.appnana.positions;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import net.sf.hannah.appnana.etc.PositionLevel;
import net.sf.hannah.appnana.model.Position;

public interface PositionRepository extends JpaRepository<Position, Long> {

    Boolean existsByName(String name);

    List<Position> findByPositionLevel(PositionLevel positionLevel);
}
