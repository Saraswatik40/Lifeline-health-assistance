package com.lifeline.dto;

import jakarta.validation.constraints.NotBlank;

public class EmergencyContactRequest {

    @NotBlank(message = "Contact name is required")
    private String name;

    private String relationship;

    @NotBlank(message = "Phone number is required")
    private String phone;

    private String category = "PERSONAL";
    private String address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
