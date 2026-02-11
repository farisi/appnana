package net.sf.hannah.appnana.employees;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.validation.Valid;
import net.sf.hannah.appnana.departement.DepartmentDto;
import net.sf.hannah.appnana.departement.DepartmentService;
import net.sf.hannah.appnana.positions.PositionDto;
import net.sf.hannah.appnana.positions.PositionService;

@RequestMapping("/employees")
@Controller
public class EmployeeController {

    private final static Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeService empSrv;

    private final DepartmentService divSrv;
    private final PositionService posSrv;

    Logger log = LoggerFactory.getLogger(EmployeeController.class);

    public EmployeeController(EmployeeService empSrv, DepartmentService divSrv, PositionService posSrv) {
        this.empSrv = empSrv;
        this.divSrv = divSrv;
        this.posSrv = posSrv;
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('EMPLOYEE_VIEW')")
    @GetMapping("")
    public String index(@PageableDefault(size = 10, page = 0, sort = "fullname") Pageable pageable, Model ui) throws IOException {
        Page<EmployeeWithRelationsDto> employeePage = empSrv.getEmployeesAndRelationsDtos(pageable);
        ui.addAttribute("items", employeePage);
        return "employees/index";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('EMPLOYEE_CREATE')")
    @GetMapping("/create")
    public String create(Model ui) {
        log.info(" start metedoe create");
        List<DepartmentDto> divItems = divSrv.findAll();
        List<PositionDto> posItems = posSrv.findAll();

        ui.addAttribute("divItems", divItems);
        ui.addAttribute("posItems", posItems);
        if (!ui.containsAttribute("employee")) {
            ui.addAttribute("employee", new EmployeeRequest());
        }
        return "employees/create";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('EMPLOYEE_VIEW')")
    @GetMapping("/{id}")
    public String show(@PathVariable("id") Long id, Model ui) throws IOException {
        EmployeeDto item = empSrv.getById(id);
        ui.addAttribute("item", item);
        return "employees/detail";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('EMPLOYEE_EDIT')")
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") Long id, Model ui) throws Exception {
        EmployeeRequest request = empSrv.findById(id);
        List<DepartmentDto> divItems = divSrv.findAll();
        List<PositionDto> posItems = posSrv.findAll();

        ui.addAttribute("divItems", divItems);
        ui.addAttribute("posItems", posItems);
        if (!ui.containsAttribute("employee")) {
            ui.addAttribute("employee", request);
        }
        return "employees/edit";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('EMPLOYEE_CREATE')")
    @PostMapping("")
    public String store(@Valid @ModelAttribute("employee") EmployeeRequest employee,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.employee", result);
            redirectAttributes.addFlashAttribute("employee", employee);
            redirectAttributes.addFlashAttribute("fail", "Gagal menyimpan pengguna!");
            return "redirect:/employees/create";
        }

        if (employee.getIsCreateUser()) {
            redirectAttributes.addFlashAttribute("success", " Berhasil menambahkan pegawai dan pengguna!");
        } else {
            redirectAttributes.addFlashAttribute("success", "Berhasil menambahkan pegawai!");
        }
        empSrv.save(employee);
        return "redirect:/employees";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('EMPLOYEE_CREATE')")
    @PostMapping("/{id}/create-account")
    public String createAkun(@PathVariable("id") Long employeeId, RedirectAttributes redirect) {
        empSrv.createAccount(employeeId);
        redirect.addFlashAttribute("success", "Berhasil menambah akun untuk employee ");
        return "redirect:/employees";
    }

    @PreAuthorize("hasAuthority('SUPER_ACT') or hasAuthority('EMPLOYEE_EDIT')")
    @PatchMapping("/{id}")
    public RedirectView update(@PathVariable("id") Long employeeId, @Valid @ModelAttribute("employee") EmployeeRequest request, BindingResult result, RedirectAttributes redirect) {
        logger.info(" Start metode update ");

        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.employee", result);
            redirect.addFlashAttribute("employee", request);
            redirect.addFlashAttribute("fail", "Gagal menyimpan data!");
            return new RedirectView("/employees/" + employeeId + "/edit");
        }
        empSrv.save(request);
        redirect.addFlashAttribute("success", "Berhasil menyimpan data!");
        return new RedirectView("/employees");
    }

}
