package com.lifeline.repository;

import com.lifeline.entity.SymptomCheckLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SymptomCheckLogRepository extends JpaRepository<SymptomCheckLog, Long> {
    List<SymptomCheckLog> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserId(Long userId);
}
