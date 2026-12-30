package com.lifeline.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class HealthProfileRequest {

    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 130, message = "Age must be realistic")
    private Integer age;

    private String gender;
    private String bloodGroup;

    @Min(value = 30, message = "Height must be at least 30 cm")
    @Max(value = 260, message = "Height must be realistic")
    private Double heightCm;

    @Min(value = 1, message = "Weight must be at least 1 kg")
    @Max(value = 400, message = "Weight must be realistic")
    private Double weightKg;

    private String allergies;
    private String chronicConditions;
    private String emergencyContact;
    private String emergencyContactName;
    private String address;

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(Double heightCm) {
        this.heightCm = heightCm;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getChronicConditions() {
        return chronicConditions;
    }

    public void setChronicConditions(String chronicConditions) {
        this.chronicConditions = chronicConditions;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
