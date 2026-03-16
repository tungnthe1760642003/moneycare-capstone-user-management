package com.management.user.service.impl;

import com.management.user.Utils.TimeZoneUtil;
import com.management.user.dto.dashboard.*;
import com.management.user.model.EntityCategory;
import com.management.user.model.DateRange;
import com.management.user.model.Transaction;
import com.management.user.repository.AccountRepository;
import com.management.user.repository.BudgetRepository;
import com.management.user.repository.EntityCategoryRepository;
import com.management.user.repository.TransactionRepository;
import com.management.user.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final EntityCategoryRepository entityCategoryRepository;
    private final AccountRepository accountRepository;

    private LocalDate toLocalDate(Object v) {
        if (v instanceof LocalDate) return (LocalDate) v;
        if (v instanceof java.sql.Date) return ((java.sql.Date) v).toLocalDate();
        if (v instanceof java.sql.Timestamp) return ((java.sql.Timestamp) v).toLocalDateTime().toLocalDate();
        return LocalDate.parse(v.toString());
    }

    private BigDecimal safeBig(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal) return (BigDecimal) v;
        return new BigDecimal(v.toString());
    }

    @Override
    public DashboardOverviewDto getOverview(UUID userId, DateRange range) {
        return getOverview(userId, range, 0, 4, 0, 10);
    }

    @Override
    public DashboardOverviewDto getOverview(UUID userId, DateRange range, int todayPage, int todaySize, int recentPage, int recentSize) {
        // ✅ Vietnam Timezone Support: Convert to Vietnam time (+07:00)
        LocalDate startDate = range.getStartDate();
                LocalDate endDate   = range.getEndDate();

        OffsetDateTime startOfRange = TimeZoneUtil.startOfDayVietnam(startDate);
        OffsetDateTime endOfRange = TimeZoneUtil.endOfDayVietnam(endDate);

        // ========== SUM RANGE ==========
        BigDecimal rangeExpense = safeBig(
                transactionRepository.sumByUserAndTypeAndDateRange(
                        userId, "expense", startOfRange, endOfRange
                )
        );

        BigDecimal rangeIncome = safeBig(
                transactionRepository.sumByUserAndTypeAndDateRange(
                        userId, "income", startOfRange, endOfRange
                )
        );

        BigDecimal rangeNet = rangeIncome.subtract(rangeExpense);

        // ========== TODAY IN VIETNAM TIMEZONE ==========
        LocalDate today = TimeZoneUtil.todayVietnam();

        OffsetDateTime todayStart = TimeZoneUtil.startOfDayVietnam(today);
        OffsetDateTime todayEnd = TimeZoneUtil.endOfDayVietnam(today);

        // === Today Transactions (paginated) ===
        Page<Transaction> todayTxPage = transactionRepository
                .findTransactionsOfDayPaged(userId, todayStart, todayEnd, PageRequest.of(todayPage, todaySize));

        List<TransactionItemDto> todayTx = todayTxPage.getContent()
                .stream()
                .map(t -> mapToTransactionItemDto(t))
                .toList();

        // ========== CATEGORY BREAKDOWN (group by code để fix merge guest data) ==========
        // Query mới: group theo code thay vì category_id
        // Điều này đảm bảo transactions từ guest (có categoryId khác) vẫn được gộp đúng
        List<Object[]> byCatRaw = transactionRepository
                .sumByCategoryCodeForUserAndTypeAndDateRange(
                        userId, "expense", startOfRange, endOfRange
                );

        log.info("=== DEBUG SUM BY CATEGORY CODE ===");
        for (Object[] r : byCatRaw) {
            log.info("code={} | total={} | name={}", r[0], r[1], r[2]);
        }

        // Query trả về: [code, total, name, icon, color]
        List<CategorySummaryDto> byCategory = byCatRaw.stream()
                .map(r -> {
                    String code = r[0] != null ? r[0].toString() : null;
                    BigDecimal total = safeBig(r[1]);
                    String name = r[2] != null ? r[2].toString() : "Khác";
                    String icon = r[3] != null ? r[3].toString() : null;
                    String color = r[4] != null ? r[4].toString() : null;

                    // Tìm categoryId của user theo code (để FE có thể navigate)
                    UUID userCategoryId = null;
                    if (code != null) {
                        userCategoryId = entityCategoryRepository.findFirstByOwnerUserIdAndCodeOrderByCategoryIdAsc(userId, code)
                                .map(EntityCategory::getCategoryId)
                                .orElse(null);
                    }

                    return CategorySummaryDto.builder()
                            .categoryId(userCategoryId)
                            .categoryCode(code)
                            .categoryName(name)
                            .icon(icon)
                            .color(color)
                            .totalAmount(total)
                            .build();
                })
                .toList();

        // ========== DAILY TREND ==========
        List<Object[]> dailyRaw = transactionRepository
                .dailySumByUserAndTypeAndDateRange(
                        userId, "expense", startOfRange, endOfRange
                );

        List<TimeSeriesPointDto> daily = dailyRaw.stream()
                .map(r -> TimeSeriesPointDto.builder()
                        .date(toLocalDate(r[0]))
                        .value(safeBig(r[1]))
                        .build())
                .toList();

        // ========== RECENT TRANSACTIONS (paginated) ==========
        Page<Transaction> recentTxPage = transactionRepository
                .findByOwnerUserIdOrderByCreatedAtDesc(userId, PageRequest.of(recentPage, recentSize));

        List<TransactionItemDto> recentTransactions = recentTxPage.getContent()
                .stream()
                .map(t -> mapToTransactionItemDto(t))
                .toList();

        // ========== RETURN DTO ==========
        return DashboardOverviewDto.builder()
                .summaryExpense(rangeExpense)
                .summaryIncome(rangeIncome)
                .summaryNet(rangeNet)
                .rangeByCategory(byCategory)
                .rangeExpenseDaily(daily)
                // Recent transactions pagination
                .recentTransactions(recentTransactions)
                .recentPage(recentTxPage.getNumber())
                .recentTotalPages(recentTxPage.getTotalPages())
                .recentTotalItems(recentTxPage.getTotalElements())
                .recentHasNext(recentTxPage.hasNext())
                // Today transactions pagination
                .transactionsOfDay(todayTx)
                .todayPage(todayTxPage.getNumber())
                .todayTotalPages(todayTxPage.getTotalPages())
                .todayTotalItems(todayTxPage.getTotalElements())
                .todayHasNext(todayTxPage.hasNext())
                .build();
    }

    private TransactionItemDto mapToTransactionItemDto(Transaction t) {
        EntityCategory cat = Optional.ofNullable(t.getCategoryId())
                .flatMap(entityCategoryRepository::findById)
                .orElse(null);
        return TransactionItemDto.builder()
                .id(t.getId())
                .type(t.getType().name().toLowerCase())
                .occurredAt(t.getOccurredAt())
                .note(t.getNote())
                .amount(t.getAmountMinor())
                .currency(t.getCurrency())
                .categoryId(t.getCategoryId())
                .categoryName(cat != null ? cat.getName() : "Khác")
                .categoryIcon(cat != null ? cat.getIcon() : null)
                .categoryColor(cat != null ? cat.getColor() : null)
                .ownerGuestId(t.getOwnerGuestId())
                .build();
    }
}
