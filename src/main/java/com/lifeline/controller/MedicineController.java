package com.lifeline.controller;

import com.lifeline.dto.MedicineRequest;
import com.lifeline.entity.Medicine;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.MedicineService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService medicineService;
    private final CurrentUserService currentUserService;

    public MedicineController(MedicineService medicineService, CurrentUserService currentUserService) {
        this.medicineService = medicineService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<List<Medicine>> getMyMedicines() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(medicineService.getUserMedicines(user.getId()));
    }

    @PostMapping
    public ResponseEntity<Medicine> add(@Valid @RequestBody MedicineRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(medicineService.addMedicine(user, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicine> update(@PathVariable Long id, @Valid @RequestBody MedicineRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(medicineService.updateMedicine(id, request, user, currentUserService.isAdmin(user)));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<Medicine> toggle(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(medicineService.toggleActive(id, user, currentUserService.isAdmin(user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        medicineService.deleteMedicine(id, user, currentUserService.isAdmin(user));
        return ResponseEntity.ok(Map.of("message", "Medicine reminder deleted"));
    }
}
