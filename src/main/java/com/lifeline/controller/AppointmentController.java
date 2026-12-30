package com.lifeline.controller;

import com.lifeline.dto.AppointmentRequest;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.AppointmentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final CurrentUserService currentUserService;

    public AppointmentController(AppointmentService appointmentService, CurrentUserService currentUserService) {
        this.appointmentService = appointmentService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getMyAppointments() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(appointmentService.getUserAppointments(user.getId()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> book(@Valid @RequestBody AppointmentRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.bookAppointment(user, request));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancel(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(appointmentService.updateStatus(id, "CANCELLED", user, currentUserService.isAdmin(user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        appointmentService.deleteAppointment(id, user, currentUserService.isAdmin(user));
        return ResponseEntity.ok(Map.of("message", "Appointment deleted successfully"));
    }
}
