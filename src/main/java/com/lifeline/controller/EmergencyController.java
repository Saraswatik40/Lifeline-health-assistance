package com.lifeline.controller;

import com.lifeline.dto.EmergencyContactRequest;
import com.lifeline.entity.EmergencyContact;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.EmergencyService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emergency")
public class EmergencyController {

    private final EmergencyService emergencyService;
    private final CurrentUserService currentUserService;

    public EmergencyController(EmergencyService emergencyService, CurrentUserService currentUserService) {
        this.emergencyService = emergencyService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/public")
    public ResponseEntity<List<EmergencyContact>> publicHelplines() {
        return ResponseEntity.ok(emergencyService.getPublicHelplines());
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getEmergencyData() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(emergencyService.getUserEmergencyData(user));
    }

    @PostMapping("/contacts")
    public ResponseEntity<EmergencyContact> addContact(@Valid @RequestBody EmergencyContactRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(emergencyService.addPersonalContact(user, request));
    }

    @PutMapping("/contacts/{id}")
    public ResponseEntity<EmergencyContact> updateContact(@PathVariable Long id,
                                                          @Valid @RequestBody EmergencyContactRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(emergencyService.updatePersonalContact(id, request, user, currentUserService.isAdmin(user)));
    }

    @DeleteMapping("/contacts/{id}")
    public ResponseEntity<Map<String, String>> deleteContact(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        emergencyService.deletePersonalContact(id, user, currentUserService.isAdmin(user));
        return ResponseEntity.ok(Map.of("message", "Emergency contact deleted"));
    }
}
