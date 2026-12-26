package com.warehouseos.shared.api;

import java.net.URI;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global RFC 9457 ProblemDetail exception handler (WOS-PLT-007).
 * Never leaks stack traces or sensitive SQL details to clients.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String ERROR_TYPE_PREFIX = "https://docs.warehouseos.dev/errors/";

    @ExceptionHandler(WosException.class)
    public ResponseEntity<ProblemDetail> handleWosException(WosException ex) {
        WosErrorCode ec = ex.getErrorCode();
        ProblemDetail pd = buildProblem(ec, ex.getMessage(), List.of());
        return ResponseEntity.status(ec.status())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of(
                        "field", fe.getField(),
                        "message", fe.getDefaultMessage() == null ? "invalid" : fe.getDefaultMessage()))
                .toList();
        ProblemDetail pd = buildProblem(
                WosErrorCode.VALIDATION_FAILED,
                "Request validation failed.",
                fieldErrors);
        return ResponseEntity.status(WosErrorCode.VALIDATION_FAILED.status())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetail> handleMissingHeader(MissingRequestHeaderException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Missing required request header: " + ex.getHeaderName());
        pd.setTitle("Missing Required Header");
        pd.setType(URI.create(ERROR_TYPE_PREFIX + "MISSING_HEADER"));
        pd.setProperty("code", "MISSING_HEADER");
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (correlationId != null) {
            pd.setProperty("correlationId", correlationId);
        }
        pd.setProperty("fieldErrors", List.of());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
        log.error("Unhandled exception [correlationId={}]", MDC.get(CorrelationIdFilter.MDC_KEY), ex);
        ProblemDetail pd = buildProblem(
                WosErrorCode.INTERNAL_ERROR,
                "An unexpected error occurred. Reference correlationId when contacting support.",
                List.of());
        return ResponseEntity.status(WosErrorCode.INTERNAL_ERROR.status())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    private ProblemDetail buildProblem(
            WosErrorCode errorCode,
            String detail,
            List<Map<String, String>> fieldErrors) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(errorCode.status(), detail);
        pd.setTitle(errorCode.title());
        pd.setType(URI.create(ERROR_TYPE_PREFIX + errorCode.code()));
        pd.setProperty("code", errorCode.code());
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (correlationId != null) {
            pd.setProperty("correlationId", correlationId);
        }
        pd.setProperty("fieldErrors", fieldErrors);
        return pd;
    }
}
