package com.apisentinel.repository;

import com.apisentinel.entity.ResponseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ResponseHistoryRepository extends JpaRepository<ResponseHistory, Long> {

    Page<ResponseHistory> findByApiIdOrderByCheckedAtDesc(Long apiId, Pageable pageable);

    List<ResponseHistory> findByApiIdAndCheckedAtBetweenOrderByCheckedAtAsc(
            Long apiId, Instant from, Instant to);

    @Query("SELECT AVG(rh.responseTime) FROM ResponseHistory rh WHERE rh.api.id = :apiId AND rh.checkedAt >= :from")
    Double avgResponseTime(@Param("apiId") Long apiId, @Param("from") Instant from);

    @Query("SELECT MIN(rh.responseTime) FROM ResponseHistory rh WHERE rh.api.id = :apiId AND rh.checkedAt >= :from AND rh.responseTime IS NOT NULL")
    Long minResponseTime(@Param("apiId") Long apiId, @Param("from") Instant from);

    @Query("SELECT MAX(rh.responseTime) FROM ResponseHistory rh WHERE rh.api.id = :apiId AND rh.checkedAt >= :from")
    Long maxResponseTime(@Param("apiId") Long apiId, @Param("from") Instant from);

    @Query("SELECT COUNT(rh) FROM ResponseHistory rh WHERE rh.api.id = :apiId AND rh.checkedAt >= :from")
    Long countChecks(@Param("apiId") Long apiId, @Param("from") Instant from);

    @Query("SELECT COUNT(rh) FROM ResponseHistory rh WHERE rh.api.id = :apiId AND rh.isHealthy = true AND rh.checkedAt >= :from")
    Long countHealthyChecks(@Param("apiId") Long apiId, @Param("from") Instant from);

    @Query("SELECT rh FROM ResponseHistory rh WHERE rh.api.id = :apiId ORDER BY rh.checkedAt DESC")
    List<ResponseHistory> findLatestByApiId(@Param("apiId") Long apiId, Pageable pageable);

    @Query("SELECT COUNT(rh) FROM ResponseHistory rh WHERE rh.api.user.id = :userId AND rh.isHealthy = false AND rh.checkedAt >= :from")
    Long countFailuresByUserId(@Param("userId") Long userId, @Param("from") Instant from);

    @Query(value = """
        SELECT DATE_TRUNC('hour', checked_at) as hour, 
               AVG(response_time) as avg_time,
               COUNT(*) as total,
               SUM(CASE WHEN is_healthy THEN 1 ELSE 0 END) as healthy
        FROM response_history 
        WHERE api_id = :apiId AND checked_at >= :from
        GROUP BY DATE_TRUNC('hour', checked_at)
        ORDER BY hour ASC
        """, nativeQuery = true)
    List<Object[]> findHourlyStats(@Param("apiId") Long apiId, @Param("from") Instant from);
}
