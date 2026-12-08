package com.erp.employee.controller;

import com.erp.employee.dto.EmployeeRequest;
import com.erp.employee.dto.EmployeeResponse;
import com.erp.employee.exception.ApiException;
import com.erp.employee.service.EmployeeService;
import com.erp.employee.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;
    private final FileStorageService files;

    public EmployeeController(EmployeeService service, FileStorageService files) {
        this.service = service;
        this.files = files;
    }

    // ADMIN: list / search
    @GetMapping
    public Page<EmployeeResponse> list(@RequestParam(defaultValue = "") String q,
                                       @RequestParam(required = false) Long departmentId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size) {
        return service.list(q, departmentId, page, size).map(EmployeeResponse::from);
    }

    // ADMIN + USER: own record (matched by Google e-mail)
    @GetMapping("/me")
    public EmployeeResponse me(@AuthenticationPrincipal OidcUser user) {
        return EmployeeResponse.from(service.getByEmail(user.getEmail()));
    }

    @GetMapping("/{id}")
    public EmployeeResponse get(@PathVariable Long id) {
        return EmployeeResponse.from(service.get(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmployeeResponse> create(@Valid @ModelAttribute EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(EmployeeResponse.from(service.create(request)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EmployeeResponse update(@PathVariable Long id, @Valid @ModelAttribute EmployeeRequest request) {
        return EmployeeResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // any logged in user: photo file
    @GetMapping("/photos/{filename}")
    public ResponseEntity<Resource> photo(@PathVariable String filename) {
        Resource r = files.load(filename);
        MediaType type = filename.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePrivate()).body(r);
    }
}
