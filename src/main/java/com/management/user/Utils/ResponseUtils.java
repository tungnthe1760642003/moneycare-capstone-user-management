package com.management.user.Utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.management.user.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.TimeZone;

public class ResponseUtils {

    private static final ObjectMapper mapper = new ObjectMapper(); // Chỉ tạo 1 lần để tái sử dụng

    static {
        // Đăng ký JavaTimeModule để hỗ trợ OffsetDateTime
        mapper.registerModule(new JavaTimeModule());
        // Set timezone Việt Nam cho Jackson
        mapper.setTimeZone(TimeZone.getTimeZone(TimeZoneUtil.VIETNAM_ZONE));
        // Không write dates as timestamps (dùng ISO-8601 format thay vào)
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * Gửi lỗi dưới dạng JSON response.
     *
     * @param httpResponse Response object của servlet
     * @param status       HTTP status code
     * @param message      Message lỗi trả về
     * @throws IOException Nếu có lỗi khi ghi dữ liệu vào response
     */
    public static void sendErrorResponse(HttpServletResponse httpResponse, int status, String message) throws IOException {
        ErrorResponse error = new ErrorResponse(status, message);

        // Set thông tin HTTP response
        httpResponse.setStatus(status);
        httpResponse.setContentType("application/json");
        httpResponse.setCharacterEncoding("UTF-8");
        // Chuyển đổi object ErrorResponse thành JSON và ghi vào response (với Vietnam timezone)
        httpResponse.getWriter().write(mapper.writeValueAsString(error));
    }
}
