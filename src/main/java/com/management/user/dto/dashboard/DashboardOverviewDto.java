package com.management.user.dto.dashboard;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewDto {

    // FE SUMMARY (range)
    private BigDecimal summaryExpense;
    private BigDecimal summaryIncome;
    private BigDecimal summaryNet;

    // Charts
    private List<CategorySummaryDto> rangeByCategory;
    private List<TimeSeriesPointDto> rangeExpenseDaily;

    // Transactions with pagination
    private List<TransactionItemDto> recentTransactions;
    private int recentPage;
    private int recentTotalPages;
    private long recentTotalItems;
    private boolean recentHasNext;

    private List<TransactionItemDto> transactionsOfDay;
    private int todayPage;
    private int todayTotalPages;
    private long todayTotalItems;
    private boolean todayHasNext;
}
