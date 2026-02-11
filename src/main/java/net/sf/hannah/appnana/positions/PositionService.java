package net.sf.hannah.appnana.positions;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import net.sf.hannah.appnana.etc.PositionLevel;

public interface PositionService {

    PositionDto create(PositionDto positionDto);

    PositionDto read(Long id);

    PositionDto update(Long id, PositionDto positionDto);

    void delete(Long id);

    Page<PositionDto> findAll(Pageable pageable);

    List<PositionDto> findAll();

    Boolean isPositionExist(String name);

    List<PositionDto> findByPositonLevel(PositionLevel p);
}
