package com.medicore.service;

import com.medicore.entity.*;
import com.medicore.exception.ConflictException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DoctorPrescriptionStatusTest {
    private final UserDetailsImpl doctor = new UserDetailsImpl(7L, "Doctor", "doctor@example.com", "", List.of());
    private int saves;
    private int notices;
    private int audits;
    private int pushes;

    @Test
    void onlyPrescribingDoctorCanChangeStatus() {
        Prescription rx = prescription(9L, Prescription.PrescriptionStatus.ACTIVE);
        assertThatThrownBy(() -> service(rx).updatePrescriptionStatus(4L, Prescription.PrescriptionStatus.CANCELLED, doctor))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(saves).isZero();
    }

    @Test
    void cancellingAndReactivatingNotifiesPatient() {
        Prescription rx = prescription(7L, Prescription.PrescriptionStatus.ACTIVE);
        DoctorService service = service(rx);
        assertThat(service.updatePrescriptionStatus(4L, Prescription.PrescriptionStatus.CANCELLED, doctor).getStatus())
                .isEqualTo(Prescription.PrescriptionStatus.CANCELLED);
        assertThat(service.updatePrescriptionStatus(4L, Prescription.PrescriptionStatus.ACTIVE, doctor).getStatus())
                .isEqualTo(Prescription.PrescriptionStatus.ACTIVE);
        assertThat(saves).isEqualTo(2);
        assertThat(notices).isEqualTo(2);
        assertThat(audits).isEqualTo(2);
        assertThat(pushes).isEqualTo(2);
    }

    @Test
    void expiredPrescriptionCannotBeReactivated() {
        Prescription rx = prescription(7L, Prescription.PrescriptionStatus.CANCELLED);
        rx.setExpiryDate(LocalDate.now().minusDays(1));
        assertThatThrownBy(() -> service(rx).updatePrescriptionStatus(4L, Prescription.PrescriptionStatus.ACTIVE, doctor))
                .isInstanceOf(ConflictException.class);
        assertThat(saves).isZero();
    }

    @SuppressWarnings("unchecked")
    private <T> T repository(Class<T> type, java.util.function.Function<String, Object> action) {
        return (T) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> action.apply(method.getName()));
    }

    private DoctorService service(Prescription rx) {
        PrescriptionRepository prescriptions = repository(PrescriptionRepository.class, name -> switch (name) {
            case "findByIdForUpdate" -> Optional.of(rx);
            case "save" -> { saves++; yield rx; }
            default -> throw new UnsupportedOperationException(name);
        });
        NotificationRepository notifications = repository(NotificationRepository.class, name -> {
            if (name.equals("save")) { notices++; return null; }
            throw new UnsupportedOperationException(name);
        });
        AuditLogRepository audit = repository(AuditLogRepository.class, name -> {
            if (name.equals("save")) { audits++; return null; }
            throw new UnsupportedOperationException(name);
        });
        QueueWebSocketService websocket = new QueueWebSocketService(null) {
            @Override public void sendUserNotification(String email) { pushes++; }
        };
        return new DoctorService(null, null, null, prescriptions, null, null, null,
                notifications, audit, websocket, null);
    }

    private Prescription prescription(Long doctorId, Prescription.PrescriptionStatus status) {
        User prescriber = new User(); prescriber.setId(doctorId);
        User patient = new User(); patient.setId(8L); patient.setEmail("patient@example.com");
        Prescription rx = new Prescription();
        rx.setDoctor(prescriber); rx.setPatient(patient); rx.setMedicationName("Example medication");
        rx.setPrescribedDate(LocalDate.now()); rx.setStatus(status);
        return rx;
    }
}
