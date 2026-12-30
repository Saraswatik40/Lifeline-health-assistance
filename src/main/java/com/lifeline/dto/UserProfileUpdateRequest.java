package com.lifeline.dto;

import jakarta.validation.constraints.NotBlank;

public class UserProfileUpdateRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String phone;
    private HealthProfileRequest healthProfile;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public HealthProfileRequest getHealthProfile() {
        return healthProfile;
    }

    public void setHealthProfile(HealthProfileRequest healthProfile) {
        this.healthProfile = healthProfile;
    }
}
