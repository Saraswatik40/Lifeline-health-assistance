package com.lifeline.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class SymptomCheckRequest {

    @NotEmpty(message = "Select or enter at least one symptom")
    private List<String> symptoms;

    private String duration = "1-3 days";
    private String severity = "MODERATE";
    private String additionalNotes;

    public List<String> getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(List<String> symptoms) {
        this.symptoms = symptoms;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }
}
