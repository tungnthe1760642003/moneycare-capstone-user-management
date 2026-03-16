package com.management.user.controller;

import com.management.user.dto.ApiResponse;
import com.management.user.dto.error.FieldErrorResponse;
import com.management.user.exception.UsernameTakenException;
import com.management.user.exception.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsernameTakenException.class)
    public ResponseEntity<ApiResponse<FieldErrorResponse>> handleUsernameTaken(UsernameTakenException ex) {
        FieldErrorResponse body = FieldErrorResponse.builder()
                .message("Tên người dùng đã tồn tại")
                .fieldErrors(Map.of("username", "Tên người dùng đã được sử dụng"))
                .suggestions(ex.getSuggestions())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.fail("USERNAME_TAKEN", body));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<FieldErrorResponse>> handleValidation(ValidationException ex) {
        FieldErrorResponse body = FieldErrorResponse.builder()
                .message(ex.getMessage())
                .fieldErrors(ex.getField() != null ? Map.of(ex.getField(), ex.getMessage()) : Map.of())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(ex.getErrorCode(), body));
    }
}
