package com.management.user.repository;

import com.management.user.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    List<Budget> findByOwnerUserIdAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqual(
            UUID ownerUserId,
            LocalDate date1,
            LocalDate date2
    );
}
