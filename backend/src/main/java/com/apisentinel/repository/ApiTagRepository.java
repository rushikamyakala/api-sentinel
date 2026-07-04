package com.apisentinel.repository;

import com.apisentinel.entity.ApiTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApiTagRepository extends JpaRepository<ApiTag, Long> {
    List<ApiTag> findByUserId(Long userId);
    boolean existsByUserIdAndName(Long userId, String name);
}
