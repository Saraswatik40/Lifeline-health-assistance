package com.lifeline.service;

import com.lifeline.entity.HealthProfile;
import com.lifeline.entity.HealthTip;
import com.lifeline.entity.User;
import com.lifeline.repository.AppointmentRepository;
import com.lifeline.repository.DoctorRepository;
import com.lifeline.repository.HealthProfileRepository;
import com.lifeline.repository.HealthTipRepository;
import com.lifeline.repository.MedicalRecordRepository;
import com.lifeline.repository.MedicineRepository;
import com.lifeline.repository.SymptomCheckLogRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository recordRepository;
    private final MedicineRepository medicineRepository;
    private final SymptomCheckLogRepository symptomLogRepository;
    private final HealthProfileRepository profileRepository;
    private final HealthProfileService profileService;
    private final HealthTipRepository tipRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentService appointmentService;

    public DashboardService(AppointmentRepository appointmentRepository,
                            MedicalRecordRepository recordRepository,
                            MedicineRepository medicineRepository,
                            SymptomCheckLogRepository symptomLogRepository,
                            HealthProfileRepository profileRepository,
                            HealthProfileService profileService,
                            HealthTipRepository tipRepository,
                            DoctorRepository doctorRepository,
                            AppointmentService appointmentService) {
        this.appointmentRepository = appointmentRepository;
        this.recordRepository = recordRepository;
        this.medicineRepository = medicineRepository;
        this.symptomLogRepository = symptomLogRepository;
        this.profileRepository = profileRepository;
        this.profileService = profileService;
        this.tipRepository = tipRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentService = appointmentService;
    }

    public Map<String, Object> getUserSummary(User user) {
        Long userId = user.getId();
        HealthProfile profile = profileRepository.findByUserId(userId).orElse(null);

        long totalAppointments = appointmentRepository.countByUserId(userId);
        long pendingAppointments = appointmentRepository.countByUserIdAndStatus(userId, "PENDING");
        long confirmedAppointments = appointmentRepository.countByUserIdAndStatus(userId, "CONFIRMED");
        long recordCount = recordRepository.countByUserId(userId);
        long activeMedicines = medicineRepository.countByUserIdAndActiveTrue(userId);
        long symptomChecks = symptomLogRepository.countByUserId(userId);
        long totalDoctors = doctorRepository.count();

        List<Map<String, Object>> recentAppointments = appointmentService.getUserAppointments(userId)
                .stream().limit(5).toList();
        List<HealthTip> tips = tipRepository.findAllByOrderByCreatedAtDesc();
        HealthTip featuredTip = tips.isEmpty() ? null : tips.get(0);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalAppointments", totalAppointments);
        stats.put("upcomingAppointments", pendingAppointments + confirmedAppointments);
        stats.put("pendingAppointments", pendingAppointments);
        stats.put("confirmedAppointments", confirmedAppointments);
        stats.put("medicalRecords", recordCount);
        stats.put("activeMedicines", activeMedicines);
        stats.put("symptomChecks", symptomChecks);
        stats.put("availableDoctors", totalDoctors);
        stats.put("profileCompletion", profileService.calculateCompletion(user, profile));

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("user", Map.of(
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole()
        ));
        summary.put("stats", stats);
        summary.put("bloodGroup", profile != null && profile.getBloodGroup() != null ? profile.getBloodGroup() : "Not set");
        summary.put("recentAppointments", recentAppointments);
        summary.put("recentRecords", recordRepository.findByUserIdOrderByRecordDateDescIdDesc(userId).stream().limit(4).toList());
        summary.put("recentMedicines", medicineRepository.findByUserIdOrderByReminderTimeAsc(userId).stream().limit(4).toList());
        summary.put("featuredTip", featuredTip);
        return summary;
    }
}
