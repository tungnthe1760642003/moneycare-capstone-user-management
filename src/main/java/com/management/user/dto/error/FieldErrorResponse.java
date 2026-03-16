// com.management.user.dto.error.FieldErrorResponse.java
package com.management.user.dto.error;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FieldErrorResponse {
    private String message;                 // thông điệp chung
    private Map<String, String> fieldErrors;// key: field, value: lỗi
    private Object payloadEcho;             // echo lại payload user đã gửi
    private List<String> suggestions;       // gợi ý username (nếu có)
}
