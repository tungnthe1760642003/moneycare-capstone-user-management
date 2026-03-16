package com.management.user.repository;

import com.management.user.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findTop20ByOwnerUserIdOrderByOccurredAtDesc(UUID ownerUserId);

    // Paginated recent transactions
    Page<Transaction> findByOwnerUserIdOrderByCreatedAtDesc(UUID ownerUserId, Pageable pageable);

    // ✅ SUM by type + date range
    @Query(value = """
        select coalesce(sum(t.amount_minor), 0)
        from transactions.transactions t
        where t.owner_user_id = :ownerUserId
          and t.type = CAST(:type AS transactions.txn_type)
          and t.occurred_at between :start and :end
        """, nativeQuery = true)
    BigDecimal sumByUserAndTypeAndDateRange(
            @Param("ownerUserId") UUID ownerUserId,
            @Param("type") String type,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    // ✅ SUM for budget
    @Query(value = """
        select coalesce(sum(t.amount_minor), 0)
        from transactions.transactions t
        where t.owner_user_id = :ownerUserId
          and t.type = CAST(:type AS transactions.txn_type)
          and t.occurred_at between :start and :end
          and (:categoryId is null or t.category_id = :categoryId)
          and (:accountId  is null or t.account_id  = :accountId)
        """, nativeQuery = true)
    BigDecimal sumForBudget(
            @Param("ownerUserId") UUID ownerUserId,
            @Param("type") String type,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end,
            @Param("categoryId") UUID categoryId,
            @Param("accountId") UUID accountId
    );

    // ✅ SUM by category (legacy - group by category_id)
    @Query(value = """
        select t.category_id, coalesce(sum(t.amount_minor), 0)
        from transactions.transactions t
        where t.owner_user_id = :ownerUserId
          and t.type = CAST(:type AS transactions.txn_type)
          and t.occurred_at between :start and :end
        group by t.category_id
        """, nativeQuery = true)
    List<Object[]> sumByCategoryForUserAndTypeAndDateRange(
            @Param("ownerUserId") UUID ownerUserId,
            @Param("type") String type,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    /**
     * ✅ SUM by category CODE - Fix cho trường hợp merge guest data
     * Join với entity_categories để lấy code, group theo code thay vì category_id
     * Điều này đảm bảo transactions từ guest (có categoryId khác) vẫn được gộp đúng
     * với category của user (cùng code)
     */
    @Query(value = """
        select ec.code, 
               coalesce(sum(t.amount_minor), 0) as total,
               max(ec.name) as name,
               max(ec.icon) as icon,
               max(ec.color) as color
        from transactions.transactions t
        left join public.entity_categories ec on t.category_id = ec.category_id
        where t.owner_user_id = :ownerUserId
          and t.type = CAST(:type AS transactions.txn_type)
          and t.occurred_at between :start and :end
        group by ec.code
        order by total desc
        """, nativeQuery = true)
    List<Object[]> sumByCategoryCodeForUserAndTypeAndDateRange(
            @Param("ownerUserId") UUID ownerUserId,
            @Param("type") String type,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    // ✅ SUM by day
    @Query(value = """
        select date(t.occurred_at) as d,
               coalesce(sum(t.amount_minor), 0)
        from transactions.transactions t
        where t.owner_user_id = :ownerUserId
          and t.type = CAST(:type AS transactions.txn_type)
          and t.occurred_at between :start and :end
        group by date(t.occurred_at)
        order by d
        """, nativeQuery = true)
    List<Object[]> dailySumByUserAndTypeAndDateRange(
            @Param("ownerUserId") UUID ownerUserId,
            @Param("type") String type,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    // ✅ JPQL query → dùng TxnType trực tiếp
    @Query("""
        select t 
        from Transaction t
        where t.ownerUserId = :ownerUserId
          and t.occurredAt between :start and :end
        order by t.occurredAt desc
        """)
    List<Transaction> findTransactionsOfDay(
            @Param("ownerUserId") UUID ownerUserId,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    // Paginated transactions of day
    @Query("""
        select t 
        from Transaction t
        where t.ownerUserId = :ownerUserId
          and t.occurredAt between :start and :end
        order by t.createdAt desc
        """)
    Page<Transaction> findTransactionsOfDayPaged(
            @Param("ownerUserId") UUID ownerUserId,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end,
            Pageable pageable
    );

    // ✅ Check if category is used by any transaction
    boolean existsByCategoryId(UUID categoryId);

    // ✅ Count transactions using a category
    long countByCategoryId(UUID categoryId);
}
