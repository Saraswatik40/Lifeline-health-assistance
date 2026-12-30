package com.lifeline.service;

import com.lifeline.dto.AppointmentRequest;
import com.lifeline.entity.Appointment;
import com.lifeline.entity.Doctor;
import com.lifeline.entity.User;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.AppointmentRepository;
import com.lifeline.repository.DoctorRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("PENDING", "CONFIRMED", "COMPLETED", "CANCELLED");

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    public Map<String, Object> bookAppointment(User user, AppointmentRequest request) {
        Appointment appointment = new Appointment();
        appointment.setUser(user);

        if (request.getDoctorId() != null) {
            Doctor doctor = doctorRepository.findById(request.getDoctorId()).orElse(null);
            if (doctor != null) {
                appointment.setDoctor(doctor);
                appointment.setDoctorName(doctor.getFullName());
                appointment.setSpecialization(doctor.getSpecialization());
            } else {
                appointment.setDoctorName(request.getDoctorName().trim());
                appointment.setSpecialization(request.getSpecialization().trim());
            }
        } else {
            appointment.setDoctorName(request.getDoctorName().trim());
            appointment.setSpecialization(request.getSpecialization().trim());
        }

        String type = request.getConsultationType() != null ? request.getConsultationType().toUpperCase() : "IN_PERSON";
        appointment.setConsultationType("VIDEO".equals(type) ? "VIDEO" : "IN_PERSON");
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setNotes(request.getNotes());
        appointment.setStatus("PENDING");

        return toMap(appointmentRepository.save(appointment), false);
    }

    public List<Map<String, Object>> getUserAppointments(Long userId) {
        return appointmentRepository.findByUserIdOrderByAppointmentDateDescAppointmentTimeDesc(userId)
                .stream()
                .map(a -> toMap(a, false))
                .toList();
    }

    public List<Map<String, Object>> getAllAppointmentsForAdmin() {
        return appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeDesc()
                .stream()
                .map(a -> toMap(a, true))
                .toList();
    }

    public Map<String, Object> updateStatus(Long id, String status, User user, boolean isAdmin) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getUser().getId().equals(user.getId()) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to update this appointment");
        }

        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid appointment status: " + status);
        }
        if (!isAdmin && !"CANCELLED".equals(normalized)) {
            throw new AccessDeniedException("Only administrators can mark appointments as " + normalized);
        }

        appointment.setStatus(normalized);
        return toMap(appointmentRepository.save(appointment), isAdmin);
    }

    public void deleteAppointment(Long id, User user, boolean isAdmin) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getUser().getId().equals(user.getId()) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to delete this appointment");
        }
        appointmentRepository.delete(appointment);
    }

    public Map<String, Object> toMap(Appointment a, boolean includePatient) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("doctorId", a.getDoctor() != null ? a.getDoctor().getId() : null);
        map.put("doctorName", a.getDoctorName());
        map.put("specialization", a.getSpecialization());
        map.put("consultationType", a.getConsultationType());
        map.put("appointmentDate", a.getAppointmentDate());
        map.put("appointmentTime", a.getAppointmentTime());
        map.put("status", a.getStatus());
        map.put("notes", a.getNotes());
        if (a.getDoctor() != null) {
            map.put("hospital", a.getDoctor().getHospital());
            map.put("consultationFee", a.getDoctor().getConsultationFee());
        }
        if (includePatient && a.getUser() != null) {
            map.put("patientId", a.getUser().getId());
            map.put("patientName", a.getUser().getFullName());
            map.put("patientEmail", a.getUser().getEmail());
        }
        return map;
    }
}
