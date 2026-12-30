package com.lifeline.service;

import com.lifeline.dto.DoctorRequest;
import com.lifeline.entity.Doctor;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.DoctorRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> getActiveDoctors(String specialization, String search) {
        List<Doctor> doctors;
        if (specialization != null && !specialization.isBlank() && !"ALL".equalsIgnoreCase(specialization)) {
            doctors = doctorRepository.findByActiveTrueAndSpecializationIgnoreCaseContaining(specialization.trim());
        } else {
            doctors = doctorRepository.findByActiveTrueOrderByFullNameAsc();
        }
        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            return doctors.stream()
                    .filter(d -> (d.getFullName() != null && d.getFullName().toLowerCase().contains(q))
                            || (d.getSpecialization() != null && d.getSpecialization().toLowerCase().contains(q))
                            || (d.getHospital() != null && d.getHospital().toLowerCase().contains(q)))
                    .toList();
        }
        return doctors;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAllByOrderByFullNameAsc();
    }

    public Doctor getDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
    }

    public Doctor createDoctor(DoctorRequest request) {
        Doctor doctor = new Doctor();
        apply(doctor, request);
        return doctorRepository.save(doctor);
    }

    public Doctor updateDoctor(Long id, DoctorRequest request) {
        Doctor doctor = getDoctor(id);
        apply(doctor, request);
        return doctorRepository.save(doctor);
    }

    public void deleteDoctor(Long id) {
        Doctor doctor = getDoctor(id);
        doctorRepository.delete(doctor);
    }

    private void apply(Doctor doctor, DoctorRequest request) {
        doctor.setFullName(request.getFullName().trim());
        doctor.setSpecialization(request.getSpecialization().trim());
        doctor.setHospital(request.getHospital());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setConsultationFee(request.getConsultationFee());
        doctor.setAvailableDays(request.getAvailableDays());
        doctor.setAvailableHours(request.getAvailableHours());
        doctor.setRating(request.getRating() != null ? request.getRating() : 4.8);
        doctor.setBio(request.getBio());
        doctor.setActive(request.getActive() != null ? request.getActive() : Boolean.TRUE);
    }
}
