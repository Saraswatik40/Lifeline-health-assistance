package com.lifeline.controller;

import com.lifeline.dto.DoctorRequest;
import com.lifeline.dto.HealthTipRequest;
import com.lifeline.entity.Doctor;
import com.lifeline.entity.HealthTip;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.AdminService;
import com.lifeline.service.AppointmentService;
import com.lifeline.service.DoctorService;
import com.lifeline.service.HealthTipService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final HealthTipService tipService;
    private final CurrentUserService currentUserService;

    public AdminController(AdminService adminService,
                           DoctorService doctorService,
                           AppointmentService appointmentService,
                           HealthTipService tipService,
                           CurrentUserService currentUserService) {
        this.adminService = adminService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.tipService = tipService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(adminService.getSystemStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> users() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(@PathVariable Long id) {
        User admin = currentUserService.getCurrentUser();
        return ResponseEntity.ok(adminService.toggleUserEnabled(id, admin));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<Map<String, Object>> updateRole(@PathVariable Long id,
                                                          @RequestBody Map<String, String> body) {
        User admin = currentUserService.getCurrentUser();
        return ResponseEntity.ok(adminService.updateUserRole(id, body.get("role"), admin));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<Map<String, Object>>> allAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointmentsForAdmin());
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<Map<String, Object>> updateAppointmentStatus(@PathVariable Long id,
                                                                       @RequestBody Map<String, String> body) {
        User admin = currentUserService.getCurrentUser();
        return ResponseEntity.ok(appointmentService.updateStatus(id, body.get("status"), admin, true));
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> allDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @PostMapping("/doctors")
    public ResponseEntity<Doctor> createDoctor(@Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.createDoctor(request));
    }

    @PutMapping("/doctors/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Long id, @Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.ok(doctorService.updateDoctor(id, request));
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<Map<String, String>> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.ok(Map.of("message", "Doctor removed"));
    }

    @PostMapping("/tips")
    public ResponseEntity<HealthTip> createTip(@Valid @RequestBody HealthTipRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipService.createTip(request));
    }

    @PutMapping("/tips/{id}")
    public ResponseEntity<HealthTip> updateTip(@PathVariable Long id, @Valid @RequestBody HealthTipRequest request) {
        return ResponseEntity.ok(tipService.updateTip(id, request));
    }

    @DeleteMapping("/tips/{id}")
    public ResponseEntity<Map<String, String>> deleteTip(@PathVariable Long id) {
        tipService.deleteTip(id);
        return ResponseEntity.ok(Map.of("message", "Health tip deleted"));
    }
}
