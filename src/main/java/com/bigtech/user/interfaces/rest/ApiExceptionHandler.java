package com.bigtech.user.interfaces.rest;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bigtech.user.domain.exception.EmailAlreadyRegisteredException;
import com.bigtech.user.domain.exception.EmailNotVerifiedException;
import com.bigtech.user.domain.exception.InvalidCredentialsException;
import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.exception.InvalidGoogleTokenException;
import com.bigtech.user.domain.exception.PasswordMismatchException;
import com.bigtech.user.domain.exception.UserNotFoundException;
import com.bigtech.user.domain.exception.WrongCurrentPasswordException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String MESSAGE_KEY = "message";
    private static final String FIELDS_KEY = "fields";
    private static final String VALIDATION_FAILED = "Validation failed";

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<Map<String, Object>> emailTaken(final EmailAlreadyRegisteredException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> invalidCredentials(final InvalidCredentialsException ex) {
        return error(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<Map<String, Object>> emailNotVerified(final EmailNotVerifiedException ex) {
        return error(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(InvalidEmailTokenException.class)
    public ResponseEntity<Map<String, Object>> invalidEmailToken(final InvalidEmailTokenException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(PasswordMismatchException.class)
    public ResponseEntity<Map<String, Object>> passwordMismatch(final PasswordMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(WrongCurrentPasswordException.class)
    public ResponseEntity<Map<String, Object>> wrongCurrentPassword(final WrongCurrentPasswordException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(InvalidGoogleTokenException.class)
    public ResponseEntity<Map<String, Object>> invalidGoogleToken(final InvalidGoogleTokenException ex) {
        return error(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> userNotFound(final UserNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(final MethodArgumentNotValidException ex) {
        final Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> fields.put(e.getField(), e.getDefaultMessage()));
        final Map<String, Object> body = new LinkedHashMap<>();
        body.put(MESSAGE_KEY, VALIDATION_FAILED);
        body.put(FIELDS_KEY, fields);
        return ResponseEntity.badRequest().body(body);
    }

    private static ResponseEntity<Map<String, Object>> error(final HttpStatus status, final String message) {
        return ResponseEntity.status(status).body(Map.of(MESSAGE_KEY, message));
    }
}
