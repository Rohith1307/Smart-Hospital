package com.medicore.service;

import com.medicore.entity.AuditLog;
import com.medicore.entity.ConsultationNote;
import com.medicore.entity.Prescription;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.ConsultationNoteRepository;
import com.medicore.repository.PrescriptionRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PatientHistoryService {
    private final ConsultationNoteRepository notes;
    private final PrescriptionRepository prescriptions;
    private final AuditLogRepository audit;
    private final UserRepository users;

    public PatientHistoryService(ConsultationNoteRepository notes, PrescriptionRepository prescriptions,
                                 AuditLogRepository audit, UserRepository users) {
        this.notes = notes;
        this.prescriptions = prescriptions;
        this.audit = audit;
        this.users = users;
    }

    @Transactional
    public void hideNote(Long id, UserDetailsImpl patient) {
        ConsultationNote note = notes.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("ConsultationNote", "id", id));
        if (!note.getPatient().getId().equals(patient.getId()) || Boolean.TRUE.equals(note.getIsPrivate()))
            throw new ResourceNotFoundException("ConsultationNote", "id", id);
        if (note.getHiddenFromPatientAt() != null) return;
        note.setHiddenFromPatientAt(LocalDateTime.now());
        notes.save(note);
        log(patient, "CONSULTATION_HISTORY_REMOVE", "ConsultationNote", id, "Removed from patient's history");
    }

    @Transactional
    public int clearNotes(UserDetailsImpl patient) {
        int count = notes.hideAllFromPatient(patient.getId(), LocalDateTime.now());
        if (count > 0) log(patient, "CONSULTATION_HISTORY_CLEAR", "ConsultationNote", null,
                "Removed " + count + " notes from patient's history");
        return count;
    }

    @Transactional
    public void hidePrescription(Long id, UserDetailsImpl patient) {
        Prescription rx = prescriptions.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", id));
        if (!rx.getPatient().getId().equals(patient.getId()))
            throw new ResourceNotFoundException("Prescription", "id", id);
        if (rx.getHiddenFromPatientAt() != null) return;
        rx.setHiddenFromPatientAt(LocalDateTime.now());
        prescriptions.save(rx);
        log(patient, "PRESCRIPTION_HISTORY_REMOVE", "Prescription", id, "Removed from patient's history");
    }

    @Transactional
    public int clearPrescriptions(UserDetailsImpl patient) {
        int count = prescriptions.hideAllFromPatient(patient.getId(), LocalDateTime.now());
        if (count > 0) log(patient, "PRESCRIPTION_HISTORY_CLEAR", "Prescription", null,
                "Removed " + count + " prescriptions from patient's history");
        return count;
    }

    private void log(UserDetailsImpl patient, String action, String resourceType, Long resourceId, String details) {
        audit.save(AuditLog.builder().user(users.getReferenceById(patient.getId()))
                .action(action).resourceType(resourceType).resourceId(resourceId).details(details).build());
    }
}
