package com.apisentinel.repository;

import com.apisentinel.entity.Api;
import com.apisentinel.enums.ApiStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiRepository extends JpaRepository<Api, Long>, JpaSpecificationExecutor<Api>  {

    List<Api> findByUserIdAndIsActiveTrue(Long userId);

    Page<Api> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT a FROM Api a WHERE a.isActive = true AND a.isMonitoringPaused = false")
    List<Api> findAllActiveForMonitoring();

    @Query("SELECT a FROM Api a WHERE a.user.id = :userId AND a.lastStatus = :status")
    List<Api> findByUserIdAndLastStatus(@Param("userId") Long userId, @Param("status") ApiStatus status);

    @Query("SELECT COUNT(a) FROM Api a WHERE a.user.id = :userId AND a.isActive = true")
    long countActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Api a WHERE a.user.id = :userId AND a.lastStatus = 'HEALTHY'")
    long countHealthyByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Api a WHERE a.user.id = :userId AND a.lastStatus = 'DOWN'")
    long countDownByUserId(@Param("userId") Long userId);

    @Query("SELECT AVG(a.lastResponseTime) FROM Api a WHERE a.user.id = :userId AND a.lastResponseTime IS NOT NULL")
    Double avgResponseTimeByUserId(@Param("userId") Long userId);

    @Query("SELECT a FROM Api a LEFT JOIN FETCH a.tags WHERE a.id = :id AND a.user.id = :userId")
    Optional<Api> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT a FROM Api a WHERE a.user.id = :userId ORDER BY a.lastResponseTime DESC NULLS LAST")
    List<Api> findTopSlowApis(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT a FROM Api a WHERE a.user.id = :userId AND a.lastStatus = 'DOWN' ORDER BY a.lastCheckedAt DESC")
    List<Api> findTopFailedApis(@Param("userId") Long userId, Pageable pageable);
    @Query("SELECT a FROM Api a WHERE a.user.email = :email")
List<Api> findByUserEmail(@Param("email") String email);
}
