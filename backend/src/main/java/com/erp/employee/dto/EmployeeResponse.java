package com.erp.employee.dto;

import com.erp.employee.entity.Employee;

public record EmployeeResponse(Long id, String employeeCode, String firstName, String lastName,
                               String email, String title, String photoUrl,
                               Long departmentId, String departmentName) {
    public static EmployeeResponse from(Employee e) {
        String photo = e.getPhotographPath() == null ? null : "/api/employees/photos/" + e.getPhotographPath();
        return new EmployeeResponse(e.getId(), e.getEmployeeCode(), e.getFirstName(), e.getLastName(),
                e.getEmail(), e.getTitle(), photo, e.getDepartment().getId(), e.getDepartment().getName());
    }
}
