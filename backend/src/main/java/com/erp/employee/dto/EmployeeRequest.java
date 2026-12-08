package com.erp.employee.dto;

import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

/** Bound from multipart/form-data (create + update). */
public class EmployeeRequest {

    /** Optional. Blank on create = auto generate. On update, a new value changes the employee id. */
    @Pattern(regexp = "^$|^[A-Za-z0-9_-]{3,20}$",
             message = "Employee id must be 3-20 characters: letters, digits, '-' or '_'")
    private String employeeCode;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be at most 50 characters")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .'-]*$", message = "First name may contain letters, spaces, '.', ''' and '-' only")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must be at most 50 characters")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .'-]*$", message = "Last name may contain letters, spaces, '.', ''' and '-' only")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 100, message = "Email must be at most 100 characters")
    private String email;

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be at most 100 characters")
    private String title;

    @NotNull(message = "Department is required")
    private Long departmentId;

    private MultipartFile photo;

    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public MultipartFile getPhoto() { return photo; }
    public void setPhoto(MultipartFile photo) { this.photo = photo; }
}
