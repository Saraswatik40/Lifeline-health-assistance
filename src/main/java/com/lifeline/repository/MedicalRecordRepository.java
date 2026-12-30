package com.lifeline.repository;

import com.lifeline.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByUserId(Long userId);
    List<MedicalRecord> findByUserIdOrderByRecordDateDescIdDesc(Long userId);
    long countByUserId(Long userId);
}
