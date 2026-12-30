package com.lifeline.repository;

import com.lifeline.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByUserId(Long userId);
    List<Appointment> findByUserIdOrderByAppointmentDateDescAppointmentTimeDesc(Long userId);
    List<Appointment> findAllByOrderByAppointmentDateDescAppointmentTimeDesc();
    long countByUserId(Long userId);
    long countByUserIdAndStatus(Long userId, String status);
    long countByStatus(String status);
}
