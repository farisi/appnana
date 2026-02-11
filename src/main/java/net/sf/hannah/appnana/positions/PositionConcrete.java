package net.sf.hannah.appnana.positions;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.employees.EmployeeRepository;
import net.sf.hannah.appnana.etc.PositionLevel;
import net.sf.hannah.appnana.model.Position;

@Service
@Transactional(readOnly = true)
public class PositionConcrete implements PositionService {

    private final PositionRepository repo;
    private final EmployeeRepository empRepo;

    public PositionConcrete(PositionRepository repo, EmployeeRepository empRepo) {
        this.repo = repo;
        this.empRepo = empRepo;
    }

    @Transactional
    @Override
    public PositionDto create(PositionDto req) {
        Position p = repo.save(new Position(req.positionLevel(), req.name(), req.description()));
        return PositionDto.fromEntity(p);
    }

    @Override
    public PositionDto read(Long id) {
        Position position = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        return PositionDto.fromEntity(position);
    }

    @Transactional
    @Override
    public PositionDto update(Long id, PositionDto req) {
        Position position = repo.findById(id).orElseThrow(() -> new RuntimeException("Halaman tidak ditemukan!"));
        position.setId(req.id());
        position.setName(req.name());
        position.setDesc(req.description());

        return PositionDto.fromEntity(position);
    }

    @Override
    public void delete(Long id) {
        if (empRepo.existsByPositionId(id)) {
            throw new IllegalStateException("Tidak dapat menghapus Posisi karena masih digunakan oleh karyawan");
        }
        repo.deleteById(id);
    }

    @Override
    public Page<PositionDto> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<PositionDto> findAll() {
        return repo.findAll()
                .stream()
                .map(i -> PositionDto.fromEntity(i))
                .toList();
    }

    @Override
    public Boolean isPositionExist(String name) {
        return repo.existsByName(name);
    }

    @Override
    public List<PositionDto> findByPositonLevel(PositionLevel p) {
        return repo.findByPositionLevel(p)
                .stream()
                .map((c) -> PositionDto.fromEntity(c))
                .toList();
    }

}
