package com.management.user.dto;

import com.management.user.dto.error.FieldErrorResponse;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiResponse<T> {

    private int status;
    private String message;
    private T data; // Dữ liệu tùy chỉnh (có thể null)

    // ===== Success =====
    public static ApiResponse<String> success(String message) {
        return ApiResponse.<String>builder()
                .status(200)
                .message(message)
                .data(null)
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .status(200)
                .message(message)
                .data(data)
                .build();
    }

    // ===== Fail (FieldErrorResponse) =====
    public static ApiResponse<FieldErrorResponse> fail(String code, FieldErrorResponse body) {
        return ApiResponse.<FieldErrorResponse>builder()
                .status(409) // HTTP Conflict (username trùng)
                .message(code) // hoặc "USERNAME_TAKEN"
                .data(body)
                .build();
    }

    // ===== Generic Fail (có thể dùng cho lỗi khác) =====
    public static <T> ApiResponse<T> fail(int status, String message, T data) {
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .data(data)
                .build();
    }
}
