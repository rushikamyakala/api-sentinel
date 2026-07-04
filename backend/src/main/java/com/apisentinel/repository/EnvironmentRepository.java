package com.apisentinel.repository;

import com.apisentinel.entity.Environment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnvironmentRepository extends JpaRepository<Environment, Long> {
    List<Environment> findByUserId(Long userId);
    boolean existsByUserIdAndName(Long userId, String name);
}
