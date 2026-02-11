package net.sf.hannah.appnana.positions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/positions")
class PositionRestController {

    private final PositionService service;

    public PositionRestController(PositionService service) {
        this.service = service;
    }

    @PostMapping()
    public ResponseEntity<?> store(@Valid @RequestBody PositionDto positionDto) {
        return ResponseEntity.ok(service.create(positionDto));
    }
}
