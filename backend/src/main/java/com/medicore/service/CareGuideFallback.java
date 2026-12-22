package com.medicore.service;

import com.medicore.dto.response.CareGuideResponse;
import java.util.Locale;

/** Basic workspace navigation when the separate AI service cannot be reached. */
public final class CareGuideFallback {
    private CareGuideFallback() {}

    public static CareGuideResponse answer(String message, String role) {
        String question = message.toLowerCase(Locale.ROOT);
        CareGuideResponse response = new CareGuideResponse();
        response.setSource("local");
        if (containsAny(question, "appointment", "booking", "schedule", "visit")) {
            response.setReply("Open Appointments to view visits" + ("patient".equals(role) ? " and book a new appointment." : "."));
            response.setActionLabel("Open appointments");
            response.setActionPath("/" + role + "/appointments");
        } else if (containsAny(question, "notification", "alert", "care update")) {
            response.setReply("Open Notifications to see recent updates from your care workspace.");
            response.setActionLabel("Open notifications");
            response.setActionPath("/" + role + "/notifications");
        } else if (containsAny(question, "profile", "password", "setting", "account")) {
            response.setReply("Open Settings to manage your profile, password, and display preferences.");
            response.setActionLabel("Open settings");
            response.setActionPath("/" + role + "/settings");
        } else if (containsAny(question, "record", "prescription")) {
            response.setReply("Open your workspace records to review the information available to your role.");
            response.setActionLabel("Open records");
            response.setActionPath(switch (role) {
                case "patient" -> "/patient/records";
                case "doctor" -> "/doctor/patients";
                default -> "/nurse/records";
            });
        } else if (containsAny(question, "symptom", "assessment") && "patient".equals(role)) {
            response.setReply("Use Symptom assessment to share your symptoms with your care team. A clinician reviews the result.");
            response.setActionLabel("Open symptom assessment");
            response.setActionPath("/patient/assessment");
        } else if (containsAny(question, "assigned", "assignment") && "nurse".equals(role)) {
            response.setReply("Open My patients to view the patients assigned to you.");
            response.setActionLabel("Open my patients");
            response.setActionPath("/nurse/assignments");
        } else if (containsAny(question, "queue", "intake") && !"patient".equals(role)) {
            response.setReply("Open the patient worklist to review your care flow.");
            response.setActionLabel("Open worklist");
            response.setActionPath("doctor".equals(role) ? "/doctor/queue" : "/nurse/intake");
        } else {
            response.setReply("I can still help you find app features, but online AI is temporarily unavailable. Try again shortly for general questions.");
            response.setShowOptions(true);
        }
        return response;
    }

    private static boolean containsAny(String question, String... words) {
        for (String word : words) if (question.contains(word)) return true;
        return false;
    }
}
