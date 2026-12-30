package com.lifeline.controller;

import com.lifeline.entity.Doctor;
import com.lifeline.service.DoctorService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public ResponseEntity<List<Doctor>> listDoctors(
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(doctorService.getActiveDoctors(specialization, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctor(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctor(id));
    }
}
