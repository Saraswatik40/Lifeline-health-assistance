package com.lifeline.service;

import com.lifeline.dto.MedicineRequest;
import com.lifeline.entity.Medicine;
import com.lifeline.entity.User;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.MedicineRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public List<Medicine> getUserMedicines(Long userId) {
        return medicineRepository.findByUserIdOrderByReminderTimeAsc(userId);
    }

    public Medicine addMedicine(User user, MedicineRequest request) {
        Medicine medicine = new Medicine();
        medicine.setUser(user);
        apply(medicine, request);
        return medicineRepository.save(medicine);
    }

    public Medicine updateMedicine(Long id, MedicineRequest request, User user, boolean isAdmin) {
        Medicine medicine = getOwned(id, user, isAdmin);
        apply(medicine, request);
        return medicineRepository.save(medicine);
    }

    public Medicine toggleActive(Long id, User user, boolean isAdmin) {
        Medicine medicine = getOwned(id, user, isAdmin);
        medicine.setActive(!Boolean.TRUE.equals(medicine.getActive()));
        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id, User user, boolean isAdmin) {
        Medicine medicine = getOwned(id, user, isAdmin);
        medicineRepository.delete(medicine);
    }

    private Medicine getOwned(Long id, User user, boolean isAdmin) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine reminder not found"));
        if (!medicine.getUser().getId().equals(user.getId()) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to access this medicine reminder");
        }
        return medicine;
    }

    private void apply(Medicine medicine, MedicineRequest request) {
        medicine.setMedicineName(request.getMedicineName().trim());
        medicine.setDosage(request.getDosage().trim());
        medicine.setFrequency(request.getFrequency().trim());
        medicine.setReminderTime(request.getReminderTime());
        medicine.setStartDate(request.getStartDate());
        medicine.setEndDate(request.getEndDate());
        medicine.setNotes(request.getNotes());
        medicine.setActive(request.getActive() != null ? request.getActive() : Boolean.TRUE);
    }
}
