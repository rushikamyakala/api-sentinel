package com.apisentinel.repository;

import com.apisentinel.entity.Alert;
import com.apisentinel.enums.AlertStatus;
import com.apisentinel.enums.AlertType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    Page<Alert> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Alert> findByApiIdAndStatusOrderByCreatedAtDesc(Long apiId, AlertStatus status);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.user.id = :userId AND a.status = 'OPEN'")
    long countOpenAlertsByUserId(@Param("userId") Long userId);

    Optional<Alert> findFirstByApiIdAndAlertTypeAndStatusOrderByCreatedAtDesc(
            Long apiId, AlertType alertType, AlertStatus status);

    @Query("SELECT a FROM Alert a WHERE a.user.id = :userId AND a.status = :status ORDER BY a.createdAt DESC")
    List<Alert> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") AlertStatus status, Pageable pageable);

    @Query("SELECT a FROM Alert a WHERE a.api.id = :apiId AND a.alertType = :type AND a.status = 'OPEN'")
    Optional<Alert> findOpenAlertByApiAndType(@Param("apiId") Long apiId, @Param("type") AlertType type);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.user.id = :userId AND a.createdAt >= :from")
    long countRecentAlertsByUserId(@Param("userId") Long userId, @Param("from") Instant from);
}
