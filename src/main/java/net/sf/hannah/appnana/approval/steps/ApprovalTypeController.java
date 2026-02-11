package net.sf.hannah.appnana.approval.steps;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import net.sf.hannah.appnana.departement.DepartmentService;
import net.sf.hannah.appnana.employees.EmployeeService;
import net.sf.hannah.appnana.etc.ApprovalType;
import net.sf.hannah.appnana.etc.PositionLevel;
import net.sf.hannah.appnana.positions.PositionService;

@RequestMapping("/approval-type")
@Controller
public class ApprovalTypeController {

    private final PositionService positionSrv;
    private final DepartmentService departmentSrv;
    private final EmployeeService employeeSrv;

    public ApprovalTypeController(
            PositionService positionSrv,
            DepartmentService departmentSrv,
            EmployeeService employeeSrv) {

        this.positionSrv = positionSrv;
        this.departmentSrv = departmentSrv;
        this.employeeSrv = employeeSrv;
    }

    @GetMapping("/selector")
    public String selectorFragment(
            @RequestParam ApprovalType approvalType,
            Model model
    ) {
        model.addAttribute("approvalType", approvalType);
        switch (approvalType) {
            case POSITION ->
                model.addAttribute("positions", positionSrv.findByPositonLevel(PositionLevel.GENERAL_MANAGER));
            case USER ->
                model.addAttribute("employees", employeeSrv.findByPositionPositionLevel(PositionLevel.DEPARTMENT_MANAGER));
            default ->
                model.addAttribute("departments", departmentSrv.findAll());
        }

        return "approvals/steps/fragments/selector :: selector";
    }
}
