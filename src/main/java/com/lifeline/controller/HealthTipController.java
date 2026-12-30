package com.lifeline.controller;

import com.lifeline.entity.HealthTip;
import com.lifeline.service.HealthTipService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tips")
public class HealthTipController {

    private final HealthTipService tipService;

    public HealthTipController(HealthTipService tipService) {
        this.tipService = tipService;
    }

    @GetMapping
    public ResponseEntity<List<HealthTip>> getTips(@RequestParam(required = false) String category) {
        return ResponseEntity.ok(tipService.getTips(category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthTip> getTip(@PathVariable Long id) {
        return ResponseEntity.ok(tipService.getTip(id));
    }
}
