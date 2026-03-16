package com.management.user.controller;


import com.management.user.Utils.TimeZoneUtil;
import com.management.user.dto.dashboard.DashboardOverviewDto;
import com.management.user.exception.ValidationException;
import com.management.user.model.DateRange;
import com.management.user.model.DateRangePreset;
import com.management.user.service.DashboardService;
import com.management.user.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final TokenService tokenService; // nếu cần decode thêm info

    @GetMapping("/overview")
    public DashboardOverviewDto getOverview(
            @RequestParam(value = "preset", defaultValue = "TODAY") DateRangePreset preset,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "todayPage", defaultValue = "0") int todayPage,
            @RequestParam(value = "todaySize", defaultValue = "4") int todaySize,
            @RequestParam(value = "recentPage", defaultValue = "0") int recentPage,
            @RequestParam(value = "recentSize", defaultValue = "10") int recentSize
    ) {

        // Lấy userId từ security context
        String userIdStr = (String) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();  // chính là username = userId từ Filter

        UUID userId = UUID.fromString(userIdStr);

        DateRange range = resolveDateRange(preset, startDate, endDate);
        return dashboardService.getOverview(userId, range, todayPage, todaySize, recentPage, recentSize);
    }

    private DateRange resolveDateRange(DateRangePreset preset, LocalDate start, LocalDate end) {
        LocalDate today = TimeZoneUtil.todayVietnam();

        return switch (preset) {
            case TODAY -> new DateRange(today, today);

            case LAST_7_DAYS -> new DateRange(today.minusDays(6), today);

            case THIS_MONTH -> new DateRange(
                today.withDayOfMonth(1),
                today.withDayOfMonth(today.lengthOfMonth())
            );

            case CUSTOM -> {
                LocalDate s = start != null ? start : today;
                LocalDate e = end != null ? end : today;
                
                // Validate: startDate không được lớn hơn endDate
                if (s.isAfter(e)) {
                    throw new ValidationException("startDate", "Ngày bắt đầu không thể lớn hơn ngày kết thúc", "INVALID_DATE_RANGE");
                }
                
                yield new DateRange(s, e);
            }
        };
    }
}
