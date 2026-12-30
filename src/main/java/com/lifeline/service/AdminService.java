package com.lifeline.service;

import com.lifeline.entity.User;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.AppointmentRepository;
import com.lifeline.repository.DoctorRepository;
import com.lifeline.repository.HealthTipRepository;
import com.lifeline.repository.MedicalRecordRepository;
import com.lifeline.repository.SymptomCheckLogRepository;
import com.lifeline.repository.UserRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository recordRepository;
    private final HealthTipRepository tipRepository;
    private final SymptomCheckLogRepository symptomLogRepository;

    public AdminService(UserRepository userRepository,
                        DoctorRepository doctorRepository,
                        AppointmentRepository appointmentRepository,
                        MedicalRecordRepository recordRepository,
                        HealthTipRepository tipRepository,
                        SymptomCheckLogRepository symptomLogRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.recordRepository = recordRepository;
        this.tipRepository = tipRepository;
        this.symptomLogRepository = symptomLogRepository;
    }

    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("adminUsers", userRepository.countByRole("ROLE_ADMIN"));
        stats.put("patientUsers", userRepository.countByRole("ROLE_USER"));
        stats.put("totalDoctors", doctorRepository.count());
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("pendingAppointments", appointmentRepository.countByStatus("PENDING"));
        stats.put("confirmedAppointments", appointmentRepository.countByStatus("CONFIRMED"));
        stats.put("completedAppointments", appointmentRepository.countByStatus("COMPLETED"));
        stats.put("cancelledAppointments", appointmentRepository.countByStatus("CANCELLED"));
        stats.put("totalMedicalRecords", recordRepository.count());
        stats.put("totalHealthTips", tipRepository.count());
        stats.put("totalSymptomChecks", symptomLogRepository.count());
        return stats;
    }

    public List<Map<String, Object>> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toUserMap)
                .toList();
    }

    public Map<String, Object> toggleUserEnabled(Long userId, User currentAdmin) {
        if (currentAdmin.getId().equals(userId)) {
            throw new IllegalArgumentException("You cannot disable your own admin account");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setEnabled(!Boolean.TRUE.equals(user.getEnabled()));
        return toUserMap(userRepository.save(user));
    }

    public Map<String, Object> updateUserRole(Long userId, String role, User currentAdmin) {
        if (currentAdmin.getId().equals(userId)) {
            throw new IllegalArgumentException("You cannot change your own role");
        }
        String normalized = role == null ? "" : role.trim().toUpperCase();
        if (!normalized.equals("ROLE_USER") && !normalized.equals("ROLE_ADMIN")) {
            throw new IllegalArgumentException("Role must be ROLE_USER or ROLE_ADMIN");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setRole(normalized);
        return toUserMap(userRepository.save(user));
    }

    private Map<String, Object> toUserMap(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("fullName", u.getFullName());
        m.put("email", u.getEmail());
        m.put("phone", u.getPhone());
        m.put("role", u.getRole());
        m.put("enabled", u.getEnabled());
        m.put("createdAt", u.getCreatedAt());
        m.put("appointmentCount", appointmentRepository.countByUserId(u.getId()));
        m.put("recordCount", recordRepository.countByUserId(u.getId()));
        return m;
    }
}
