package com.lifeline.config;

import com.lifeline.entity.Doctor;
import com.lifeline.entity.EmergencyContact;
import com.lifeline.entity.HealthProfile;
import com.lifeline.entity.HealthTip;
import com.lifeline.entity.User;
import com.lifeline.repository.DoctorRepository;
import com.lifeline.repository.EmergencyContactRepository;
import com.lifeline.repository.HealthProfileRepository;
import com.lifeline.repository.HealthTipRepository;
import com.lifeline.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HealthProfileRepository profileRepository;
    private final DoctorRepository doctorRepository;
    private final HealthTipRepository tipRepository;
    private final EmergencyContactRepository emergencyContactRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           HealthProfileRepository profileRepository,
                           DoctorRepository doctorRepository,
                           HealthTipRepository tipRepository,
                           EmergencyContactRepository emergencyContactRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.doctorRepository = doctorRepository;
        this.tipRepository = tipRepository;
        this.emergencyContactRepository = emergencyContactRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        backfillExistingUsers();
        seedDefaultAccounts();
        seedDoctors();
        seedHealthTips();
        seedEmergencyHelplines();
    }

    private void backfillExistingUsers() {
        List<User> allUsers = userRepository.findAll();
        boolean changed = false;
        for (User u : allUsers) {
            if (u.getRole() == null || u.getRole().isBlank()) {
                u.setRole("ROLE_USER");
                changed = true;
            }
            if (u.getEnabled() == null) {
                u.setEnabled(true);
                changed = true;
            }
            if (u.getCreatedAt() == null) {
                u.setCreatedAt(LocalDateTime.now());
                changed = true;
            }
        }
        if (changed) {
            userRepository.saveAll(allUsers);
        }
    }

    private void seedDefaultAccounts() {
        if (!userRepository.existsByEmail("admin@lifeline.com")) {
            User admin = new User();
            admin.setFullName("Life Line Admin");
            admin.setEmail("admin@lifeline.com");
            admin.setPhone("9876500001");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole("ROLE_ADMIN");
            admin.setEnabled(true);
            userRepository.save(admin);
        }

        if (!userRepository.existsByEmail("patient@lifeline.com")) {
            User patient = new User();
            patient.setFullName("Aarav Sharma");
            patient.setEmail("patient@lifeline.com");
            patient.setPhone("9876543210");
            patient.setPassword(passwordEncoder.encode("Patient@123"));
            patient.setRole("ROLE_USER");
            patient.setEnabled(true);
            User savedPatient = userRepository.save(patient);

            HealthProfile hp = new HealthProfile();
            hp.setUser(savedPatient);
            hp.setAge(28);
            hp.setGender("Male");
            hp.setBloodGroup("O+");
            hp.setHeightCm(175.0);
            hp.setWeightKg(72.0);
            hp.setAllergies("Penicillin");
            hp.setChronicConditions("None");
            hp.setEmergencyContactName("Priya Sharma");
            hp.setEmergencyContact("9876501122");
            hp.setAddress("Bengaluru, Karnataka");
            profileRepository.save(hp);
        }
    }

    private void seedDoctors() {
        if (doctorRepository.count() > 0) {
            return;
        }
        List<Doctor> doctors = List.of(
                makeDoctor("Dr. Ananya Rao", "Cardiology", "Life Line Heart Institute", 14, 800.0,
                        "Mon - Fri", "09:30 AM - 04:00 PM", 4.9,
                        "Senior interventional cardiologist specializing in preventive heart care and hypertension management."),
                makeDoctor("Dr. Vikram Mehta", "General Medicine", "City Care Multispeciality", 11, 500.0,
                        "Mon - Sat", "09:00 AM - 06:00 PM", 4.8,
                        "Experienced physician focused on primary care, diabetes management, fever clinics, and wellness checkups."),
                makeDoctor("Dr. Sneha Kulkarni", "Dermatology", "BlueCross Skin Clinic", 9, 650.0,
                        "Tue - Sat", "10:30 AM - 05:30 PM", 4.8,
                        "Clinical dermatologist treating allergies, eczema, acne, and preventive skin health."),
                makeDoctor("Dr. Rohan Verma", "Pediatrics", "Sunrise Children's Hospital", 12, 600.0,
                        "Mon - Sat", "10:00 AM - 06:30 PM", 4.9,
                        "Pediatric specialist offering child immunization guidance, growth tracking, and newborn care."),
                makeDoctor("Dr. Kavya Nair", "Neurology", "Apex Neuro Center", 13, 900.0,
                        "Mon - Fri", "11:00 AM - 05:00 PM", 4.7,
                        "Neurologist specializing in migraine relief, sleep disorders, and nerve health diagnostics."),
                makeDoctor("Dr. Arjun Desai", "Orthopedics", "Metro Bone & Joint Care", 10, 700.0,
                        "Mon - Fri", "09:30 AM - 05:00 PM", 4.8,
                        "Orthopedic surgeon specializing in sports injuries, joint pain management, and rehabilitation.")
        );
        doctorRepository.saveAll(doctors);
    }

    private void seedHealthTips() {
        if (tipRepository.count() > 0) {
            return;
        }
        List<HealthTip> tips = List.of(
                makeTip("Stay Hydrated Throughout the Day", "Hydration",
                        "Sip 2–3 liters of water daily to support energy, focus, and circulation.",
                        "Start your morning with a glass of water before tea or coffee. Keep a reusable bottle visible at your desk, and increase intake during warm weather or workouts. Pale yellow urine is a practical sign of healthy hydration.",
                        "bi-droplet-half"),
                makeTip("Build a Balanced Colorful Plate", "Nutrition",
                        "Fill half your plate with vegetables and fruits for fiber and micronutrients.",
                        "Combine whole grains, lean proteins (dal, beans, eggs, fish, yogurt), healthy fats, and colorful produce at every meal. Reducing sugary beverages and ultra-processed snacks helps keep energy steady all day.",
                        "bi-apple"),
                makeTip("Aim for 30 Minutes of Daily Movement", "Fitness",
                        "Brisk walking, cycling, or stretching protects heart and joint health.",
                        "Adults benefit from at least 150 minutes of moderate aerobic activity each week plus two light strength sessions. Even three 10-minute walks after meals improve digestion and blood sugar control.",
                        "bi-activity"),
                makeTip("Protect Your 7–9 Hours of Sleep", "Sleep",
                        "Consistent sleep and wake times sharpen memory and immune defense.",
                        "Dim lights and silence bright screens 60 minutes before bed. Keep your bedroom cool, dark, and quiet, and avoid caffeine late in the afternoon for deeper restorative sleep.",
                        "bi-moon-stars"),
                makeTip("Know Your Heart Numbers", "Heart Health",
                        "Track blood pressure, cholesterol, and resting pulse regularly.",
                        "Routine preventive screenings detect hypertension or elevated cholesterol early before symptoms appear. Pair regular checkups with low-sodium meals, stress management, and tobacco-free living.",
                        "bi-heart-pulse"),
                makeTip("Practice 4-4-4-4 Box Breathing", "Mental Health",
                        "A two-minute breathing reset lowers stress and calms racing thoughts.",
                        "Inhale slowly through your nose for 4 seconds, hold for 4 seconds, exhale gently for 4 seconds, and hold for 4 seconds. Repeat 5 cycles whenever you feel overwhelmed or tense.",
                        "bi-emoji-smile"),
                makeTip("Schedule Annual Preventive Checkups", "Preventive Care",
                        "Early screenings keep small health issues from becoming major concerns.",
                        "Keep your vaccination records, blood work, vision checks, and dental exams up to date. Store every report neatly in your Life Line Health Records vault so it's always ready for consultations.",
                        "bi-shield-check"),
                makeTip("Follow the 20-20-20 Eye Rule", "Preventive Care",
                        "Reduce digital eye strain and tension headaches during screen work.",
                        "Every 20 minutes of screen use, look at an object at least 20 feet away for 20 seconds. Blink consciously and adjust screen brightness to match ambient room lighting.",
                        "bi-eye")
        );
        tipRepository.saveAll(tips);
    }

    private void seedEmergencyHelplines() {
        if (!emergencyContactRepository.findByUserIsNullOrderByCategoryAscNameAsc().isEmpty()) {
            return;
        }
        List<EmergencyContact> helplines = List.of(
                makeHelpline("National Emergency Number", "All Emergencies (Police, Fire, Medical)", "112", "HELPLINE"),
                makeHelpline("Emergency Ambulance Service", "24x7 Medical Ambulance Dispatch", "108", "AMBULANCE"),
                makeHelpline("Maternity & Janani Ambulance", "Pregnancy & Newborn Emergency", "102", "AMBULANCE"),
                makeHelpline("National Health Helpline", "Medical Advice & Hospital Info", "104", "HELPLINE"),
                makeHelpline("Women Helpline", "24x7 Women Safety & Support", "181", "HELPLINE"),
                makeHelpline("Childline Support", "24x7 Child Assistance", "1098", "HELPLINE")
        );
        emergencyContactRepository.saveAll(helplines);
    }

    private Doctor makeDoctor(String name, String spec, String hospital, int exp, double fee,
                              String days, String hours, double rating, String bio) {
        Doctor d = new Doctor();
        d.setFullName(name);
        d.setSpecialization(spec);
        d.setHospital(hospital);
        d.setExperienceYears(exp);
        d.setConsultationFee(fee);
        d.setAvailableDays(days);
        d.setAvailableHours(hours);
        d.setRating(rating);
        d.setBio(bio);
        d.setActive(true);
        return d;
    }

    private HealthTip makeTip(String title, String category, String summary, String content, String icon) {
        HealthTip tip = new HealthTip();
        tip.setTitle(title);
        tip.setCategory(category);
        tip.setSummary(summary);
        tip.setContent(content);
        tip.setIconClass(icon);
        tip.setCreatedAt(LocalDateTime.now());
        return tip;
    }

    private EmergencyContact makeHelpline(String name, String rel, String phone, String cat) {
        EmergencyContact c = new EmergencyContact();
        c.setName(name);
        c.setRelationship(rel);
        c.setPhone(phone);
        c.setCategory(cat);
        c.setAddress("Available Nationwide 24x7");
        c.setUser(null);
        return c;
    }
}
