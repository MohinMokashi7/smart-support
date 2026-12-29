package com.smartsupport.exception;

import com.smartsupport.dto.response.ErrorResponse;
import com.smartsupport.security.SecurityExceptionHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final SecurityExceptionHandler securityHandler;

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<Object> handleNotFound(ResourceNotFoundException ex ,WebRequest request) {
        return error(request, HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidTicketStatusTransitionException.class)
    ResponseEntity<Object> handleTransition(InvalidTicketStatusTransitionException ex, WebRequest request) {
        return error(request, HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(BusinessRuleException.class)
    ResponseEntity<Object> handleBusinessRule(BusinessRuleException ex , WebRequest request) {
        return error(request, HttpStatus.BAD_REQUEST,ex.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<Object> handleConstraintViolation(WebRequest request) {
        return error(request, HttpStatus.BAD_REQUEST, "Request validation failed.");
    }

    @ExceptionHandler(AuthenticationException.class)
    void handleAuthentication(AuthenticationException ex, HttpServletRequest request,
                              HttpServletResponse response) throws IOException {
        securityHandler.commence(request, response, ex);
    }

    @ExceptionHandler(AccessDeniedException.class)
    void handleAccessDenied(AccessDeniedException ex, HttpServletRequest request,
                            HttpServletResponse response) throws IOException {
        securityHandler.handle(request, response, ex);
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<Object> handleBadCredentials(WebRequest request) {
        return error(request, HttpStatus.UNAUTHORIZED, "Invalid email or password.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Object> handleDataConflict(WebRequest request) {
        return error(request, HttpStatus.CONFLICT, "The operation conflicts with existing data.");
    }

    // Keep MVC's resolved status and headers (including Allow), replacing its error body.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                              HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (ex instanceof MethodArgumentNotValidException invalid) {
            invalid.getBindingResult().getFieldErrors().forEach(field ->
                    fields.putIfAbsent(field.getField(), validationMessage(field.getCode())));
        }
        if (ex instanceof HandlerMethodValidationException) {
            status = HttpStatus.BAD_REQUEST;
        }
        if (status.is5xxServerError()) {
            logServerError(ex, status);
        }
        String message = switch (ex) {
            case MethodArgumentNotValidException ignored -> "Request validation failed.";
            case HandlerMethodValidationException ignored -> "Request validation failed.";
            case MissingRequestHeaderException ignored -> "A required request header is missing.";
            case MissingServletRequestParameterException ignored -> "A required request parameter is missing.";
            case MethodArgumentTypeMismatchException ignored -> "A request value has an invalid type.";
            case HttpMessageNotReadableException ignored -> "The request body is missing or malformed.";
            default -> status.is5xxServerError() ? "An unexpected server error occurred." : ErrorResponse.reason(status);
        };
        return response(request, status, headers, message, fields);
    }

    // Use constraint codes so interpolated messages cannot disclose rejected values.
    private String validationMessage(String code) {
        return switch (code) {
            case "NotBlank", "NotNull", "NotEmpty" -> "This field is required.";
            case "Size" -> "Length is outside the allowed range.";
            case "Positive" -> "Must be greater than zero.";
            case "Email" -> "Must be a valid email address.";
            case null, default -> "Invalid value.";
        };
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        if (ex instanceof org.springframework.web.ErrorResponse frameworkError) {
            return handleExceptionInternal(ex, null, frameworkError.getHeaders(), frameworkError.getStatusCode(), request);
        }
        logServerError(ex, HttpStatus.INTERNAL_SERVER_ERROR);
        return error(request, HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred.");
    }

    private void logServerError(Exception ex, HttpStatusCode status) {
        // Exception messages and causes may contain credentials, SQL or request content.
        StackTraceElement[] frames = ex.getStackTrace();
        log.error("HTTP {} caused by {} at {}", status.value(), ex.getClass().getName(),
                frames.length == 0 ? "unknown location" : frames[0]);
    }

    private ResponseEntity<Object> error(WebRequest request, HttpStatus status, String message) {
        return response(request, status, HttpHeaders.EMPTY, message, Map.of());
    }

    private ResponseEntity<Object> response(WebRequest request, HttpStatusCode status, HttpHeaders headers,
                                            String message, Map<String, String> fields) {
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        ErrorResponse error = ErrorResponse.of(status, message, path, fields);
        return ResponseEntity.status(status).headers(headers).contentType(MediaType.APPLICATION_JSON).body(error);
    }
}
