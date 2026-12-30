package com.lifeline.controller;

import com.lifeline.dto.SymptomCheckRequest;
import com.lifeline.entity.SymptomCheckLog;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.SymptomCheckerService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/symptoms")
public class SymptomCheckerController {

    private final SymptomCheckerService symptomCheckerService;
    private final CurrentUserService currentUserService;

    public SymptomCheckerController(SymptomCheckerService symptomCheckerService,
                                    CurrentUserService currentUserService) {
        this.symptomCheckerService = symptomCheckerService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/check")
    public ResponseEntity<Map<String, Object>> checkSymptoms(@Valid @RequestBody SymptomCheckRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(symptomCheckerService.analyzeAndSave(user, request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<SymptomCheckLog>> getHistory() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(symptomCheckerService.getHistory(user.getId()));
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<Map<String, String>> deleteHistory(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        symptomCheckerService.deleteLog(id, user, currentUserService.isAdmin(user));
        return ResponseEntity.ok(Map.of("message", "Symptom check entry deleted"));
    }
}
