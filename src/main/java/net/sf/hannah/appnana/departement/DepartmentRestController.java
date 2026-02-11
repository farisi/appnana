package net.sf.hannah.appnana.departement;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/departments")
public class DepartmentRestController {

    private final DepartmentService service;

    public DepartmentRestController(DepartmentService service) {
        this.service = service;
    }

    public String getMethodName(@RequestParam String param) {
        return new String();
    }

    @GetMapping()
    public List<DepartmentDto> index() {
        return service.findAll();
    }

    @PostMapping()
    public ResponseEntity<?> store(@Valid @RequestBody DepartmentDto department) {
        DepartmentDto dep = service.addDepartment(department);
        return ResponseEntity.ok(dep);
    }
}
