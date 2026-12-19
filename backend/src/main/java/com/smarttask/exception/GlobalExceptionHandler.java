package com.smarttask.exception;

import com.smarttask.dto.Dtos.ErrorRes;
import com.smarttask.exception.ApiExceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorRes> build(HttpStatus s, String msg, Map<String, String> details) {
        return ResponseEntity.status(s).body(new ErrorRes(s.value(), msg, details));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorRes> validation(MethodArgumentNotValidException e) {
        Map<String, String> d = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> d.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "Validation failed", d);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorRes> unreadable(Exception e) { return build(HttpStatus.BAD_REQUEST, "Malformed request or invalid value", null); }
    @ExceptionHandler(BadRequestException.class)
    ResponseEntity<ErrorRes> bad(BadRequestException e) { return build(HttpStatus.BAD_REQUEST, e.getMessage(), null); }
    @ExceptionHandler(UnauthorizedException.class)
    ResponseEntity<ErrorRes> unauthorized(UnauthorizedException e) { return build(HttpStatus.UNAUTHORIZED, e.getMessage(), null); }
    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ErrorRes> notFound(NotFoundException e) { return build(HttpStatus.NOT_FOUND, e.getMessage(), null); }
    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ErrorRes> conflict(ConflictException e) { return build(HttpStatus.CONFLICT, e.getMessage(), null); }
    @ExceptionHandler(AiUnavailableException.class)
    ResponseEntity<ErrorRes> ai(AiUnavailableException e) { return build(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage(), null); }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorRes> other(Exception e) {
        log.error("Unhandled error", e); // details stay in the server log, never in the response
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on the server", null);
    }
}
