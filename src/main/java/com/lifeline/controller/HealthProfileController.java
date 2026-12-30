package com.lifeline.controller;

import com.lifeline.dto.HealthProfileRequest;
import com.lifeline.dto.PasswordChangeRequest;
import com.lifeline.dto.UserProfileUpdateRequest;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.HealthProfileService;
import com.lifeline.service.UserService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class HealthProfileController {

    private final HealthProfileService profileService;
    private final UserService userService;
    private final CurrentUserService currentUserService;

    public HealthProfileController(HealthProfileService profileService,
                                   UserService userService,
                                   CurrentUserService currentUserService) {
        this.profileService = profileService;
        this.userService = userService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/api/profile")
    public ResponseEntity<Map<String, Object>> getMyProfile() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(profileService.getCombinedProfile(user));
    }

    @PutMapping("/api/profile")
    public ResponseEntity<Map<String, Object>> updateMyProfile(@Valid @RequestBody UserProfileUpdateRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(profileService.updateCombinedProfile(user, request));
    }

    @PutMapping("/api/profile/password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        User user = currentUserService.getCurrentUser();
        userService.changePassword(user, request);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    // Secured backward-compatible endpoints from initial starter code
    @PostMapping("/api/health-profile/{userId}")
    public ResponseEntity<?> saveProfile(@PathVariable Long userId,
                                         @Valid @RequestBody HealthProfileRequest request) {
        currentUserService.checkOwnershipOrAdmin(userId);
        return ResponseEntity.ok(profileService.saveProfile(userId, request));
    }

    @GetMapping("/api/health-profile/{userId}")
    public ResponseEntity<?> getProfile(@PathVariable Long userId) {
        currentUserService.checkOwnershipOrAdmin(userId);
        return ResponseEntity.ok(profileService.getProfile(userId));
    }
}
