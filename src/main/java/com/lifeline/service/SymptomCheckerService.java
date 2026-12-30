package com.lifeline.service;

import com.lifeline.dto.SymptomCheckRequest;
import com.lifeline.entity.SymptomCheckLog;
import com.lifeline.entity.User;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.SymptomCheckLogRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class SymptomCheckerService {

    private final SymptomCheckLogRepository logRepository;

    public SymptomCheckerService(SymptomCheckLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public List<SymptomCheckLog> getHistory(Long userId) {
        return logRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public void deleteLog(Long id, User user, boolean isAdmin) {
        SymptomCheckLog log = logRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Symptom check record not found"));
        if (!log.getUser().getId().equals(user.getId()) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to delete this record");
        }
        logRepository.delete(log);
    }

    public Map<String, Object> analyzeAndSave(User user, SymptomCheckRequest request) {
        List<String> cleanSymptoms = request.getSymptoms().stream()
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .distinct()
                .toList();

        if (cleanSymptoms.isEmpty()) {
            throw new IllegalArgumentException("Please select or enter at least one symptom");
        }

        String combinedLower = cleanSymptoms.stream()
                .map(String::toLowerCase)
                .collect(Collectors.joining(", "));
        if (request.getAdditionalNotes() != null && !request.getAdditionalNotes().isBlank()) {
            combinedLower += " " + request.getAdditionalNotes().toLowerCase();
        }

        String severity = request.getSeverity() != null ? request.getSeverity().trim().toUpperCase() : "MODERATE";
        String duration = request.getDuration() != null && !request.getDuration().isBlank() ? request.getDuration().trim() : "1-3 days";

        boolean emergencyFlag = containsAny(combinedLower,
                "chest pain", "shortness of breath", "difficulty breathing", "fainting",
                "confusion", "sudden numbness", "slurred speech", "severe bleeding",
                "blue lips", "unconscious", "seizure");

        String specialist = "General Medicine";
        List<String> possibleCauses = new ArrayList<>();
        List<String> selfCare = new ArrayList<>();
        String urgency = "LOW";

        if (emergencyFlag) {
            urgency = "EMERGENCY";
            specialist = "Emergency Medicine / Cardiology";
            possibleCauses.add("Potential urgent cardiac, respiratory, or neurological condition requiring immediate evaluation.");
            selfCare.add("Call Emergency Ambulance (108) or National Emergency (112) immediately.");
            selfCare.add("Do not wait for symptoms to pass or drive yourself to the hospital.");
            selfCare.add("Share your Life Line Emergency Card (blood group, allergies, contact) with responders.");
        } else {
            if (containsAny(combinedLower, "palpitation", "fast heartbeat", "irregular heartbeat", "dizziness")) {
                specialist = "Cardiology";
                possibleCauses.add("Dehydration, stress/anxiety, blood pressure fluctuations, or cardiac rhythm changes.");
                selfCare.add("Sit or lie down calmly, drink water, and monitor pulse/blood pressure.");
                urgency = "HIGH";
            } else if (containsAny(combinedLower, "rash", "itching", "hives", "eczema", "acne", "skin")) {
                specialist = "Dermatology";
                possibleCauses.add("Allergic skin reaction, contact dermatitis, fungal/viral rash, or eczema.");
                selfCare.add("Avoid scratching, use mild fragrance-free soap, and keep the area clean and cool.");
                urgency = "LOW";
            } else if (containsAny(combinedLower, "migraine", "numbness", "tingling", "memory", "tremor", "severe headache")) {
                specialist = "Neurology";
                possibleCauses.add("Migraine, tension headache, nerve irritation, or fatigue/dehydration.");
                selfCare.add("Rest in a quiet, dark room, hydrate well, and avoid bright screens.");
                urgency = "MODERATE";
            } else if (containsAny(combinedLower, "joint pain", "back pain", "knee pain", "swelling", "sprain", "muscle pain")) {
                specialist = "Orthopedics";
                possibleCauses.add("Muscle strain, ligament sprain, posture-related tension, or joint inflammation.");
                selfCare.add("Rest the affected area, apply a cold/warm compress as appropriate, and avoid heavy lifting.");
                urgency = "LOW";
            } else if (containsAny(combinedLower, "fever", "cough", "sore throat", "cold", "chills", "runny nose")) {
                specialist = "General Medicine";
                possibleCauses.add("Common viral upper respiratory infection, seasonal flu, or mild bacterial infection.");
                selfCare.add("Get plenty of rest, drink warm fluids/ORS, and track temperature every 4–6 hours.");
                urgency = "MODERATE";
            } else if (containsAny(combinedLower, "nausea", "vomiting", "diarrhea", "stomach", "acidity", "abdominal")) {
                specialist = "General Medicine";
                possibleCauses.add("Gastritis/acid reflux, viral gastroenteritis, or food sensitivity.");
                selfCare.add("Stay hydrated with ORS, eat bland light foods, and avoid spicy or oily meals.");
                urgency = "MODERATE";
            } else if (containsAny(combinedLower, "fatigue", "headache", "insomnia", "weakness", "stress", "anxiety")) {
                specialist = "General Medicine";
                possibleCauses.add("Stress, inadequate sleep, dehydration, nutritional deficiency, or eye strain.");
                selfCare.add("Prioritize 7–9 hours of sleep, hydrate consistently, and take regular screen breaks.");
                urgency = "LOW";
            } else {
                specialist = "General Medicine";
                possibleCauses.add("Multiple everyday factors can contribute to these symptoms; a clinician can assess them accurately.");
                selfCare.add("Monitor symptom progression, rest, stay hydrated, and track any triggers.");
                urgency = "LOW";
            }

            if ("SEVERE".equals(severity)) {
                urgency = "HIGH";
            } else if ("MODERATE".equals(severity) && "LOW".equals(urgency)) {
                urgency = "MODERATE";
            }
            if (duration.toLowerCase().contains("week") || duration.toLowerCase().contains("month")) {
                if ("LOW".equals(urgency)) urgency = "MODERATE";
                possibleCauses.add("Because symptoms have lasted longer than a few days, a routine in-person evaluation is advised.");
            }
        }

        String assessmentText = "Urgency: " + urgency + " | Recommended Specialist: " + specialist + "\n"
                + "Possible educational causes: " + String.join(" ", possibleCauses) + "\n"
                + "Guidance: " + String.join(" ", selfCare);

        SymptomCheckLog log = new SymptomCheckLog();
        log.setUser(user);
        log.setSymptoms(String.join(", ", cleanSymptoms));
        log.setDuration(duration);
        log.setSeverity(severity);
        log.setUrgencyLevel(urgency);
        log.setAssessment(assessmentText);
        log.setRecommendedSpecialization(specialist);
        log.setCreatedAt(LocalDateTime.now());
        SymptomCheckLog saved = logRepository.save(log);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", saved.getId());
        result.put("symptoms", cleanSymptoms);
        result.put("duration", duration);
        result.put("severity", severity);
        result.put("urgencyLevel", urgency);
        result.put("recommendedSpecialization", specialist);
        result.put("possibleCauses", possibleCauses);
        result.put("selfCareGuidance", selfCare);
        result.put("emergencyAlert", emergencyFlag);
        result.put("disclaimer", "Educational triage guide only — not a medical diagnosis. Always consult a licensed doctor for clinical decisions.");
        result.put("createdAt", saved.getCreatedAt());
        return result;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }
}
