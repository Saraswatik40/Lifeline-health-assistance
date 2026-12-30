package com.lifeline.repository;

import com.lifeline.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByUserId(Long userId);
    List<Medicine> findByUserIdOrderByReminderTimeAsc(Long userId);
    long countByUserIdAndActiveTrue(Long userId);
}
