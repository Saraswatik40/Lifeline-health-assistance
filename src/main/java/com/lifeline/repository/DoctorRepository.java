package com.lifeline.repository;

import com.lifeline.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findByActiveTrueOrderByFullNameAsc();
    List<Doctor> findByActiveTrueAndSpecializationIgnoreCaseContaining(String specialization);
    List<Doctor> findAllByOrderByFullNameAsc();
}
