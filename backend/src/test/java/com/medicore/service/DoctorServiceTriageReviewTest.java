package com.medicore.service;

import com.medicore.dto.response.QueueResponse;
import com.medicore.entity.PatientQueue;
import com.medicore.entity.TriageAssessment;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.PatientQueueRepository;
import com.medicore.repository.TriageAssessmentRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DoctorServiceTriageReviewTest {
    @Test
    void urgencyOverrideRequiresClinicalRationale() {
        DoctorService service = new DoctorService(null, null, null, null, null,
                null, null, null, null, null, null);
        assertThatThrownBy(() -> service.overrideTriageAssessment(8L, "  ",
                TriageAssessment.UrgencyLevel.HIGH, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Clinical rationale is required");
    }

    @Test
    void urgencyOverrideUpdatesQueueAndBroadcasts() {
        User patient = new User();
        patient.setId(17L);
        patient.setFullName("Patient");
        User doctor = new User();
        doctor.setId(4L);
        doctor.setFullName("Dr Chen");
        TriageAssessment assessment = TriageAssessment.builder().patient(patient).build();
        assessment.setUrgencyLevel(TriageAssessment.UrgencyLevel.MODERATE);
        PatientQueue queueEntry = PatientQueue.builder()
                .triageAssessment(assessment).patient(patient)
                .urgencyLevel(TriageAssessment.UrgencyLevel.MODERATE).build();
        AtomicInteger queueSaves = new AtomicInteger();
        AtomicInteger broadcasts = new AtomicInteger();

        TriageAssessmentRepository triageRepo = (TriageAssessmentRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{TriageAssessmentRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findById" -> Optional.of(assessment);
                    case "save" -> assessment;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        PatientQueueRepository queueRepo = (PatientQueueRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{PatientQueueRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByTriageAssessmentId" -> Optional.of(queueEntry);
                    case "save" -> { queueSaves.incrementAndGet(); yield queueEntry; }
                    case "findByStatusInOrderByUrgencyLevelAscCreatedAtAsc" -> List.of();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        UserRepository users = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> doctor);
        AuditLogRepository audit = (AuditLogRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{AuditLogRepository.class},
                (proxy, method, args) -> args[0]);
        QueueWebSocketService websocket = new QueueWebSocketService(null) {
            @Override public void broadcastQueueUpdate(List<QueueResponse> queue) { broadcasts.incrementAndGet(); }
        };
        PatientService patientService = new PatientService(null, null, null, null, null, null, null, null);
        DoctorService service = new DoctorService(users, null, null, null, null, triageRepo,
                queueRepo, null, audit, websocket, patientService);
        UserDetailsImpl reviewer = new UserDetailsImpl(4L, "Dr Chen", "doctor@example.com", "", List.of());

        var result = service.overrideTriageAssessment(8L, "Reviewed symptoms", TriageAssessment.UrgencyLevel.HIGH, reviewer);

        assertThat(result.getUrgencyLevel()).isEqualTo(TriageAssessment.UrgencyLevel.HIGH);
        assertThat(assessment.getStatus()).isEqualTo(TriageAssessment.AssessmentStatus.OVERRIDDEN);
        assertThat(queueEntry.getUrgencyLevel()).isEqualTo(TriageAssessment.UrgencyLevel.HIGH);
        assertThat(queueSaves.get()).isEqualTo(1);
        assertThat(broadcasts.get()).isEqualTo(1);
    }
}
