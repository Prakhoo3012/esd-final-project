package com.erp.employee.controller;

import com.erp.employee.dto.DepartmentResponse;
import com.erp.employee.service.EmployeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Read-only here: Department CRUD belongs to use case 4.1. Used for the drop down. */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final EmployeeService service;
    public DepartmentController(EmployeeService service) { this.service = service; }

    @GetMapping
    public List<DepartmentResponse> list() { return service.listDepartments(); }
}
