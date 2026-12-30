package com.lifeline.service;

import com.lifeline.dto.HealthProfileRequest;
import com.lifeline.dto.UserProfileUpdateRequest;
import com.lifeline.entity.HealthProfile;
import com.lifeline.entity.User;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.HealthProfileRepository;
import com.lifeline.repository.UserRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class HealthProfileService {

    private final HealthProfileRepository profileRepository;
    private final UserRepository userRepository;

    public HealthProfileService(HealthProfileRepository profileRepository,
                                UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public HealthProfile saveProfile(Long userId, HealthProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HealthProfile profile = profileRepository.findByUserId(userId)
                .orElse(new HealthProfile());

        profile.setAge(request.getAge());
        profile.setGender(request.getGender());
        profile.setBloodGroup(request.getBloodGroup());
        profile.setHeightCm(request.getHeightCm());
        profile.setWeightKg(request.getWeightKg());
        profile.setAllergies(request.getAllergies());
        profile.setChronicConditions(request.getChronicConditions());
        profile.setEmergencyContact(request.getEmergencyContact());
        profile.setEmergencyContactName(request.getEmergencyContactName());
        profile.setAddress(request.getAddress());
        profile.setUser(user);

        return profileRepository.save(profile);
    }

    public HealthProfile getProfile(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Health profile not found"));
    }

    public Map<String, Object> getCombinedProfile(User user) {
        HealthProfile profile = profileRepository.findByUserId(user.getId()).orElse(null);
        return toCombinedMap(user, profile);
    }

    public Map<String, Object> updateCombinedProfile(User user, UserProfileUpdateRequest request) {
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        userRepository.save(user);

        HealthProfile savedProfile = null;
        if (request.getHealthProfile() != null) {
            savedProfile = saveProfile(user.getId(), request.getHealthProfile());
        } else {
            savedProfile = profileRepository.findByUserId(user.getId()).orElse(null);
        }
        return toCombinedMap(user, savedProfile);
    }

    public int calculateCompletion(User user, HealthProfile profile) {
        int filled = 0;
        int total = 10;
        if (hasText(user.getFullName())) filled++;
        if (hasText(user.getPhone())) filled++;
        if (profile != null) {
            if (profile.getAge() != null) filled++;
            if (hasText(profile.getGender())) filled++;
            if (hasText(profile.getBloodGroup())) filled++;
            if (profile.getHeightCm() != null) filled++;
            if (profile.getWeightKg() != null) filled++;
            if (hasText(profile.getAllergies())) filled++;
            if (hasText(profile.getEmergencyContact())) filled++;
            if (hasText(profile.getAddress())) filled++;
        }
        return Math.round((filled * 100.0f) / total);
    }

    private Map<String, Object> toCombinedMap(User user, HealthProfile profile) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.getId());
        result.put("fullName", user.getFullName());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("role", user.getRole());
        result.put("createdAt", user.getCreatedAt());
        result.put("completionPercentage", calculateCompletion(user, profile));

        Map<String, Object> hp = new LinkedHashMap<>();
        if (profile != null) {
            hp.put("id", profile.getId());
            hp.put("age", profile.getAge());
            hp.put("gender", profile.getGender());
            hp.put("bloodGroup", profile.getBloodGroup());
            hp.put("heightCm", profile.getHeightCm());
            hp.put("weightKg", profile.getWeightKg());
            hp.put("allergies", profile.getAllergies());
            hp.put("chronicConditions", profile.getChronicConditions());
            hp.put("emergencyContact", profile.getEmergencyContact());
            hp.put("emergencyContactName", profile.getEmergencyContactName());
            hp.put("address", profile.getAddress());
            if (profile.getHeightCm() != null && profile.getWeightKg() != null && profile.getHeightCm() > 0) {
                double m = profile.getHeightCm() / 100.0;
                double bmi = Math.round((profile.getWeightKg() / (m * m)) * 10.0) / 10.0;
                hp.put("bmi", bmi);
            }
        }
        result.put("healthProfile", hp);
        return result;
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
