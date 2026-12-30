package com.lifeline.service;

import com.lifeline.dto.MedicalRecordRequest;
import com.lifeline.entity.MedicalRecord;
import com.lifeline.entity.User;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.MedicalRecordRepository;
import com.lifeline.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository recordRepository;
    private final UserRepository userRepository;

    public MedicalRecordService(MedicalRecordRepository recordRepository,
                                UserRepository userRepository) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
    }

    public MedicalRecord addRecord(Long userId, MedicalRecordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        MedicalRecord record = new MedicalRecord();
        applyRequest(record, request);
        record.setUser(user);
        return recordRepository.save(record);
    }

    public List<MedicalRecord> getAllRecords(Long userId) {
        return recordRepository.findByUserIdOrderByRecordDateDescIdDesc(userId);
    }

    public MedicalRecord getRecord(Long recordId) {
        return recordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found"));
    }

    public MedicalRecord getOwnedRecord(Long recordId, User user, boolean isAdmin) {
        MedicalRecord record = getRecord(recordId);
        if (!record.getUser().getId().equals(user.getId()) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to access this medical record");
        }
        return record;
    }

    public MedicalRecord updateRecord(Long recordId, MedicalRecordRequest request, User user, boolean isAdmin) {
        MedicalRecord record = getOwnedRecord(recordId, user, isAdmin);
        applyRequest(record, request);
        return recordRepository.save(record);
    }

    public String deleteRecord(Long recordId, User user, boolean isAdmin) {
        MedicalRecord record = getOwnedRecord(recordId, user, isAdmin);
        recordRepository.delete(record);
        return "Medical record deleted successfully";
    }

    private void applyRequest(MedicalRecord record, MedicalRecordRequest request) {
        record.setRecordTitle(request.getRecordTitle().trim());
        record.setRecordType(request.getRecordType() != null && !request.getRecordType().isBlank()
                ? request.getRecordType().trim() : "General");
        record.setDoctorName(request.getDoctorName());
        record.setHospitalName(request.getHospitalName());
        record.setDescription(request.getDescription());
        record.setRecordDate(request.getRecordDate() != null ? request.getRecordDate() : LocalDate.now());
    }
}
