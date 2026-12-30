package com.lifeline.service;

import com.lifeline.entity.ChatMessage;
import com.lifeline.entity.User;
import com.lifeline.repository.ChatMessageRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatbotService {

    private final ChatMessageRepository chatMessageRepository;

    public ChatbotService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    public List<ChatMessage> getHistory(Long userId) {
        return chatMessageRepository.findByUserIdOrderByCreatedAtAscIdAsc(userId);
    }

    @Transactional
    public void clearHistory(Long userId) {
        chatMessageRepository.deleteByUserId(userId);
    }

    public Map<String, Object> processMessage(User user, String rawMessage) {
        String cleanMessage = rawMessage.trim();
        ChatMessage userMsg = chatMessageRepository.save(new ChatMessage(user, "USER", cleanMessage));

        String replyText = generateEducationalReply(cleanMessage);
        ChatMessage botMsg = chatMessageRepository.save(new ChatMessage(user, "BOT", replyText));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mode", "EDUCATIONAL_FALLBACK");
        result.put("disclaimer", "Educational Health Assistant (Offline Rule-Based Fallback) — Not a substitute for professional medical diagnosis or emergency care.");
        result.put("userMessage", userMsg);
        result.put("botMessage", botMsg);
        return result;
    }

    private String generateEducationalReply(String input) {
        String text = input.toLowerCase();

        // Emergency red-flags checked first
        if (containsAny(text, "chest pain", "can't breathe", "cannot breathe", "difficulty breathing",
                "shortness of breath", "stroke", "unconscious", "seizure", "severe bleeding",
                "heart attack", "paralysis", "suicide", "self harm", "overdose", "choking")) {
            return "[URGENT SAFETY ALERT]\n"
                    + "The symptoms you mentioned may require immediate emergency medical attention.\n\n"
                    + "• Call emergency services right away (Ambulance: 108 / National Emergency: 112).\n"
                    + "• Do not drive yourself to the hospital if you feel faint, dizzy, or have chest pain.\n"
                    + "• Stay with someone nearby and keep your phone line open.\n\n"
                    + "(Source: Educational Safety Fallback — seek immediate qualified medical help.)";
        }

        if (containsAny(text, "hello", "hi", "hey", "good morning", "good evening", "namaste")) {
            return "Hello! I am the Life Line Educational Health Assistant (Offline Mode).\n\n"
                    + "You can ask me about:\n"
                    + "• Common symptoms (fever, cold, cough, headache, acidity, fatigue)\n"
                    + "• Hydration, nutrition, exercise, and sleep habits\n"
                    + "• Blood pressure, diabetes, and preventive checkups\n"
                    + "• When to book a specialist consultation\n\n"
                    + "How can I help you today? (Educational guidance only, not a medical diagnosis.)";
        }

        if (containsAny(text, "fever", "temperature", "chills")) {
            return "About Fever (Educational Guidance):\n"
                    + "• Rest well and drink plenty of fluids (water, ORS, clear soups, coconut water).\n"
                    + "• Wear light clothing and keep the room comfortably ventilated.\n"
                    + "• Track your temperature every 4–6 hours.\n"
                    + "• Consult a General Physician if fever exceeds 102°F (38.9°C), lasts more than 3 days, or occurs with severe headache, rash, stiff neck, or breathing trouble.\n\n"
                    + "Tip: You can run the Symptom Checker or book a General Medicine consultation right from your dashboard.";
        }

        if (containsAny(text, "headache", "migraine")) {
            return "About Headaches (Educational Guidance):\n"
                    + "• Common triggers include dehydration, screen fatigue, poor sleep, skipped meals, and stress.\n"
                    + "• Drink water, rest in a quiet dim room, and try a cool compress on the forehead.\n"
                    + "• Follow the 20-20-20 rule if you work on screens.\n"
                    + "• Seek urgent care if a headache is sudden and severe ('worst headache'), follows a head injury, or comes with fever, vision loss, confusion, or weakness.";
        }

        if (containsAny(text, "cold", "cough", "sore throat", "flu", "sneezing", "runny nose")) {
            return "About Cold, Cough & Sore Throat (Educational Guidance):\n"
                    + "• Warm fluids (ginger tea, warm water with honey for adults, broth) soothe throat irritation.\n"
                    + "• Warm salt-water gargles 2–3 times daily can ease a sore throat.\n"
                    + "• Steam inhalation and adequate rest help relieve congestion.\n"
                    + "• See a doctor if symptoms worsen after 7 days, cause shortness of breath, high fever, or chest tightness.";
        }

        if (containsAny(text, "stomach", "acidity", "gas", "nausea", "vomit", "diarrhea", "indigestion")) {
            return "About Digestive Discomfort (Educational Guidance):\n"
                    + "• Sip oral rehydration solution (ORS) or water frequently to avoid dehydration.\n"
                    + "• Prefer bland, light meals (rice, banana, toast, curd) and avoid spicy, oily, or caffeinated items.\n"
                    + "• Seek prompt medical attention for severe abdominal pain, persistent vomiting, blood in stool, high fever, or signs of dehydration (dizziness, very little urine).";
        }

        if (containsAny(text, "blood pressure", "hypertension", "bp")) {
            return "About Blood Pressure Wellness (Educational Guidance):\n"
                    + "• Normal adult reading is typically around <120/80 mmHg.\n"
                    + "• Helpful habits: reduce excess sodium, walk 30 minutes daily, manage stress, limit alcohol, and avoid tobacco.\n"
                    + "• Keep track of readings at the same time each day and never change prescribed BP medicines without your doctor's approval.\n"
                    + "• If BP is 180/120 or higher with chest pain, shortness of breath, or vision changes, seek emergency care immediately.";
        }

        if (containsAny(text, "diabetes", "blood sugar", "glucose", "sugar")) {
            return "About Blood Sugar Wellness (Educational Guidance):\n"
                    + "• Balanced meals with high fiber (vegetables, legumes, whole grains), lean protein, and portion control help stabilize glucose.\n"
                    + "• Regular physical activity improves insulin sensitivity.\n"
                    + "• Routine HbA1c checks and annual eye/foot exams are important for long-term monitoring.\n"
                    + "• Consult a physician promptly for sudden dizziness, excessive thirst, frequent urination, confusion, or very high/low readings.";
        }

        if (containsAny(text, "sleep", "insomnia", "tired", "fatigue")) {
            return "About Sleep & Energy (Educational Guidance):\n"
                    + "• Aim for 7–9 hours of consistent sleep at regular bed and wake times.\n"
                    + "• Avoid bright screens and caffeine for at least 1 hour before bed (caffeine 6 hours before).\n"
                    + "• Keep your bedroom cool, dark, and quiet.\n"
                    + "• Persistent daytime fatigue lasting weeks can be linked to iron/vitamin deficiency, thyroid issues, or sleep apnea — consider discussing blood tests with a doctor.";
        }

        if (containsAny(text, "water", "hydration", "dehydrat")) {
            return "About Hydration (Educational Guidance):\n"
                    + "• Most healthy adults do well with about 2–3 liters of fluids per day (more in heat or exercise).\n"
                    + "• Pale yellow urine is a simple practical indicator of good hydration.\n"
                    + "• Keep a reusable water bottle nearby and sip regularly rather than waiting until very thirsty.";
        }

        if (containsAny(text, "stress", "anxiety", "mental", "sad", "depress", "panic", "overwhelm")) {
            return "About Stress & Mental Wellness (Educational Guidance):\n"
                    + "• Try box breathing: inhale 4s → hold 4s → exhale 4s → hold 4s for a few minutes.\n"
                    + "• Short walks, talking with trusted friends/family, regular sleep, and limiting doomscrolling can help.\n"
                    + "• You don't have to manage persistent anxiety or low mood alone — speaking with a doctor or mental health professional is a strong, healthy step.";
        }

        if (containsAny(text, "diet", "nutrition", "food", "weight", "vitamin", "bmi")) {
            return "About Nutrition & Healthy Weight (Educational Guidance):\n"
                    + "• Build balanced plates: ½ vegetables & fruits, ¼ whole grains, ¼ lean protein (dal, eggs, fish, tofu, yogurt).\n"
                    + "• Limit sugary drinks and ultra-processed snacks.\n"
                    + "• Pair nutritious meals with 150 minutes/week of moderate physical activity.\n"
                    + "• Update your height and weight inside User Profile to view your calculated BMI.";
        }

        if (containsAny(text, "medicine", "tablet", "dose", "dosage", "antibiotic", "painkiller", "prescription")) {
            return "About Safe Medicine Use (Educational Guidance):\n"
                    + "• Always take prescription medicines exactly as directed by your doctor and complete full antibiotic courses.\n"
                    + "• Never self-prescribe leftover antibiotics or double up on missed doses.\n"
                    + "• Check drug allergies in your Life Line Health Profile and tell your doctor about every supplement you take.\n"
                    + "• Use the Medicine Reminders tab in Life Line to stay on schedule safely.";
        }

        if (containsAny(text, "appointment", "doctor", "book", "consult", "specialist")) {
            return "Booking a Doctor Consultation:\n"
                    + "• Open the 'Appointments' section in the sidebar.\n"
                    + "• Browse verified specialists (Cardiology, General Medicine, Dermatology, Pediatrics, Neurology, Orthopedics).\n"
                    + "• Pick an In-Person or Video consultation slot and confirm your booking.\n"
                    + "• Your bookings are saved in MySQL and track status (Pending → Confirmed → Completed).";
        }

        return "Thanks for your question! I'm running in Educational Health Assistant (Offline Fallback) mode, so I provide general wellness guidance instead of live AI diagnosis.\n\n"
                + "For your topic (\"" + truncate(input, 90) + "\"):\n"
                + "• Note down when symptoms started, severity, and any triggers.\n"
                + "• Try our structured Symptom Checker tab for a quick triage guide and specialist suggestion.\n"
                + "• For personal medical advice, diagnosis, or prescriptions, please consult a qualified doctor via the Appointments module.\n\n"
                + "Tip: Ask me about fever, headache, cough, stomach issues, blood pressure, diabetes, sleep, stress, nutrition, or safe medicine use.";
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
