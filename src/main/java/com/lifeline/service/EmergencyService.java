package com.lifeline.service;

import com.lifeline.dto.EmergencyContactRequest;
import com.lifeline.entity.EmergencyContact;
import com.lifeline.entity.HealthProfile;
import com.lifeline.entity.User;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.EmergencyContactRepository;
import com.lifeline.repository.HealthProfileRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class EmergencyService {

    private final EmergencyContactRepository contactRepository;
    private final HealthProfileRepository profileRepository;

    public EmergencyService(EmergencyContactRepository contactRepository,
                            HealthProfileRepository profileRepository) {
        this.contactRepository = contactRepository;
        this.profileRepository = profileRepository;
    }

    public List<EmergencyContact> getPublicHelplines() {
        return contactRepository.findByUserIsNullOrderByCategoryAscNameAsc();
    }

    public Map<String, Object> getUserEmergencyData(User user) {
        List<EmergencyContact> helplines = getPublicHelplines();
        List<EmergencyContact> personal = contactRepository.findByUserIdOrderByNameAsc(user.getId());
        HealthProfile profile = profileRepository.findByUserId(user.getId()).orElse(null);

        Map<String, Object> card = new LinkedHashMap<>();
        card.put("fullName", user.getFullName());
        card.put("phone", user.getPhone());
        card.put("bloodGroup", profile != null && profile.getBloodGroup() != null ? profile.getBloodGroup() : "Not set");
        card.put("allergies", profile != null && profile.getAllergies() != null ? profile.getAllergies() : "None listed");
        card.put("chronicConditions", profile != null && profile.getChronicConditions() != null ? profile.getChronicConditions() : "None listed");
        card.put("emergencyContact", profile != null ? profile.getEmergencyContact() : null);
        card.put("emergencyContactName", profile != null ? profile.getEmergencyContactName() : null);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("helplines", helplines);
        response.put("personalContacts", personal);
        response.put("medicalCard", card);
        return response;
    }

    public EmergencyContact addPersonalContact(User user, EmergencyContactRequest request) {
        EmergencyContact contact = new EmergencyContact();
        contact.setUser(user);
        apply(contact, request);
        return contactRepository.save(contact);
    }

    public EmergencyContact updatePersonalContact(Long id, EmergencyContactRequest request, User user, boolean isAdmin) {
        EmergencyContact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency contact not found"));
        if (contact.getUser() == null || (!contact.getUser().getId().equals(user.getId()) && !isAdmin)) {
            throw new AccessDeniedException("You cannot edit this emergency contact");
        }
        apply(contact, request);
        return contactRepository.save(contact);
    }

    public void deletePersonalContact(Long id, User user, boolean isAdmin) {
        EmergencyContact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency contact not found"));
        if (contact.getUser() == null || (!contact.getUser().getId().equals(user.getId()) && !isAdmin)) {
            throw new AccessDeniedException("You cannot delete this emergency contact");
        }
        contactRepository.delete(contact);
    }

    private void apply(EmergencyContact contact, EmergencyContactRequest request) {
        contact.setName(request.getName().trim());
        contact.setRelationship(request.getRelationship());
        contact.setPhone(request.getPhone().trim());
        contact.setCategory(request.getCategory() != null && !request.getCategory().isBlank()
                ? request.getCategory().trim().toUpperCase() : "PERSONAL");
        contact.setAddress(request.getAddress());
    }
}
