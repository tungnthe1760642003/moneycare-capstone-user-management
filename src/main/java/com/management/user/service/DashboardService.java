package com.management.user.service;

import com.management.user.dto.dashboard.DashboardOverviewDto;
import com.management.user.model.DateRange;

import java.util.UUID;

public interface DashboardService {

    DashboardOverviewDto getOverview(UUID userId, DateRange range);

    DashboardOverviewDto getOverview(UUID userId, DateRange range, int todayPage, int todaySize, int recentPage, int recentSize);
}