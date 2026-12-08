package com.erp.employee.service;

import com.erp.employee.dto.DepartmentResponse;
import com.erp.employee.dto.EmployeeRequest;
import com.erp.employee.entity.Department;
import com.erp.employee.entity.Employee;
import com.erp.employee.exception.ApiException;
import com.erp.employee.repository.DepartmentRepository;
import com.erp.employee.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {

    private final EmployeeRepository employees;
    private final DepartmentRepository departments;
    private final FileStorageService files;

    public EmployeeService(EmployeeRepository employees, DepartmentRepository departments, FileStorageService files) {
        this.employees = employees;
        this.departments = departments;
        this.files = files;
    }

    // ---------- READ ----------
    @Transactional(readOnly = true)
    public Page<Employee> list(String q, Long departmentId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        return employees.search(q == null ? "" : q.trim(), departmentId,
                PageRequest.of(Math.max(page, 0), safeSize, Sort.by("employeeCode")));
    }

    @Transactional(readOnly = true)
    public Employee get(Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Employee not found."));
    }

    @Transactional(readOnly = true)
    public Employee getByEmail(String email) {
        return employees.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No employee record is linked to your email (" + email + ")."));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listDepartments() {
        return departments.findAll(Sort.by("name")).stream()
                .map(d -> {
                    long used = employees.countByDepartmentId(d.getId());
                    return new DepartmentResponse(d.getId(), d.getName(), d.getCapacity(), used,
                            Math.max(0, d.getCapacity() - used));
                }).toList();
    }

    // ---------- CREATE ----------
    @Transactional
    public Employee create(EmployeeRequest r) {
        String email = r.getEmail().trim().toLowerCase();
        Department dept = lockDepartment(r.getDepartmentId());
        if (employees.existsByEmailIgnoreCase(email))
            throw conflict("email", "An employee with this email already exists.");
        ensureCapacity(dept);

        Employee e = new Employee();
        apply(e, r, email, dept);
        e.setEmployeeCode(nextCode());

        String stored = null;
        if (hasPhoto(r)) { stored = files.store(r.getPhoto()); e.setPhotographPath(stored); }
        try {
            return employees.saveAndFlush(e);
        } catch (RuntimeException ex) {
            files.delete(stored);
            throw ex;
        }
    }

    // ---------- UPDATE ----------
    @Transactional
    public Employee update(Long id, EmployeeRequest r) {
        Employee e = get(id);
        String email = r.getEmail().trim().toLowerCase();
        if (employees.existsByEmailIgnoreCaseAndIdNot(email, id))
            throw conflict("email", "Another employee already uses this email.");

        String code = r.getEmployeeCode() == null ? "" : r.getEmployeeCode().trim().toUpperCase();
        if (!code.isEmpty() && !code.equalsIgnoreCase(e.getEmployeeCode())) {
            if (employees.existsByEmployeeCodeIgnoreCaseAndIdNot(code, id))
                throw conflict("employeeCode", "This employee id is already assigned to someone else.");
            e.setEmployeeCode(code);
        }

        Department dept = e.getDepartment();
        if (!dept.getId().equals(r.getDepartmentId())) {      // department changed -> capacity check
            dept = lockDepartment(r.getDepartmentId());
            ensureCapacity(dept);
        }
        apply(e, r, email, dept);

        String oldPhoto = e.getPhotographPath();
        String newPhoto = null;
        if (hasPhoto(r)) { newPhoto = files.store(r.getPhoto()); e.setPhotographPath(newPhoto); }
        try {
            Employee saved = employees.saveAndFlush(e);
            if (newPhoto != null) files.delete(oldPhoto);
            return saved;
        } catch (RuntimeException ex) {
            files.delete(newPhoto);
            throw ex;
        }
    }

    // ---------- DELETE ----------
    @Transactional
    public void delete(Long id) {
        Employee e = get(id);
        String photo = e.getPhotographPath();
        employees.delete(e);
        employees.flush();
        files.delete(photo);
    }

    // ---------- helpers ----------
    private void apply(Employee e, EmployeeRequest r, String email, Department dept) {
        e.setFirstName(r.getFirstName().trim());
        e.setLastName(r.getLastName().trim());
        e.setEmail(email);
        e.setTitle(r.getTitle().trim());
        e.setDepartment(dept);
    }

    private boolean hasPhoto(EmployeeRequest r) {
        return r.getPhoto() != null && !r.getPhoto().isEmpty();
    }

    private Department lockDepartment(Long id) {
        return departments.findByIdForUpdate(id).orElseThrow(() ->
                new ApiException(HttpStatus.BAD_REQUEST, "Selected department does not exist.",
                        Map.of("departmentId", "Selected department does not exist.")));
    }

    private void ensureCapacity(Department d) {
        long used = employees.countByDepartmentId(d.getId());
        if (used >= d.getCapacity()) {
            String msg = "Department '" + d.getName() + "' is full (capacity " + d.getCapacity()
                    + "). Choose another department.";
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, msg, Map.of("departmentId", msg));
        }
    }

    private String nextCode() {
        long n = employees.maxEmployeeNumber() + 1;
        String code = String.format("EMP%05d", n);
        while (employees.existsByEmployeeCodeIgnoreCase(code)) code = String.format("EMP%05d", ++n);
        return code;
    }

    private ApiException conflict(String field, String msg) {
        return new ApiException(HttpStatus.CONFLICT, msg, Map.of(field, msg));
    }
}
