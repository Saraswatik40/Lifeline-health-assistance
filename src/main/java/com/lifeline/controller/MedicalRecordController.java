package com.lifeline.controller;

import com.lifeline.dto.MedicalRecordRequest;
import com.lifeline.entity.MedicalRecord;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.MedicalRecordService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/records")
public class MedicalRecordController {

    private final MedicalRecordService recordService;
    private final CurrentUserService currentUserService;

    public MedicalRecordController(MedicalRecordService recordService, CurrentUserService currentUserService) {
        this.recordService = recordService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<List<MedicalRecord>> getMyRecords() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(recordService.getAllRecords(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecord> getOne(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(recordService.getOwnedRecord(id, user, currentUserService.isAdmin(user)));
    }

    @PostMapping
    public ResponseEntity<MedicalRecord> add(@Valid @RequestBody MedicalRecordRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recordService.addRecord(user.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalRecord> update(@PathVariable Long id,
                                                @Valid @RequestBody MedicalRecordRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(recordService.updateRecord(id, request, user, currentUserService.isAdmin(user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        String message = recordService.deleteRecord(id, user, currentUserService.isAdmin(user));
        return ResponseEntity.ok(Map.of("message", message));
    }
}
