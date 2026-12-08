package com.erp.employee.exception;

import org.springframework.http.HttpStatus;
import java.util.Collections;
import java.util.Map;

/** Expected (business / validation) errors. Mapped to a clean JSON response, never a 500. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final Map<String, String> fieldErrors;

    public ApiException(HttpStatus status, String message) {
        this(status, message, Collections.emptyMap());
    }
    public ApiException(HttpStatus status, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors;
    }
    public HttpStatus getStatus() { return status; }
    public Map<String, String> getFieldErrors() { return fieldErrors; }
}
