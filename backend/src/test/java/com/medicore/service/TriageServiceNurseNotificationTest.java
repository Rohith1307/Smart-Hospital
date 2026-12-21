package com.medicore.service;

import com.medicore.dto.request.TriageRequest;
import com.medicore.entity.Notification;
import com.medicore.entity.PatientQueue;
import com.medicore.entity.Role;
import com.medicore.entity.TriageAssessment;
import com.medicore.entity.User;
import com.medicore.integration.AiServiceClient;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.NotificationRepository;
import com.medicore.repository.PatientQueueRepository;
import com.medicore.repository.TriageAssessmentRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TriageServiceNurseNotificationTest {
    @Test
    void submissionNotifiesEveryActiveNurseSeparately() {
        TriageAssessmentRepository assessments = mock(TriageAssessmentRepository.class);
        PatientQueueRepository queue = mock(PatientQueueRepository.class);
        UserRepository users = mock(UserRepository.class);
        NotificationRepository notifications = mock(NotificationRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        AiServiceClient ai = mock(AiServiceClient.class);
        QueueWebSocketService websocket = mock(QueueWebSocketService.class);
        DoctorService doctorService = mock(DoctorService.class);
        PatientService patientService = mock(PatientService.class);
        User patient = user(7L, "Alex Johnson", "alex@example.com");
        User firstNurse = user(8L, "Nurse One", "one@example.com");
        User secondNurse = user(9L, "Nurse Two", "two@example.com");
        when(users.getReferenceById(7L)).thenReturn(patient);
        when(users.findActiveUsersByRoleName(Role.RoleName.ROLE_NURSE)).thenReturn(List.of(firstNurse, secondNurse));
        when(queue.findMaxActivePosition()).thenReturn(Optional.of(0));
        when(queue.findByStatusInOrderByPositionAsc(any())).thenReturn(List.of());
        when(assessments.save(any())).thenAnswer(call -> call.getArgument(0));
        when(queue.save(any())).thenAnswer(call -> call.getArgument(0));
        doAnswer(call -> {
            TriageAssessment assessment = call.getArgument(0);
            assessment.setUrgencyLevel(TriageAssessment.UrgencyLevel.HIGH);
            return null;
        }).when(ai).assessTriage(any(), any());

        TriageRequest request = new TriageRequest();
        request.setPrimarySymptom("Chest pain");
        request.setSeverityScore(7);
        request.setAge(36);
        new TriageService(assessments, queue, users, notifications, audit, ai, websocket,
                doctorService, patientService).submitAssessment(request,
                new UserDetailsImpl(7L, "Alex Johnson", "alex@example.com", "", List.of()));

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(notifications, times(3)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(n -> n.getUser().getId())
                .containsExactly(7L, 8L, 9L);
        assertThat(saved.getAllValues().subList(1, 3)).allSatisfy(n -> {
            assertThat(n.getTitle()).isEqualTo("New Symptom Assessment");
            assertThat(n.getMessage()).contains("Alex Johnson", "Patient intake");
            assertThat(n.getResourceType()).isEqualTo("queue");
            assertThat(n.getType()).isEqualTo(Notification.NotificationType.QUEUE_UPDATE);
            assertThat(n.getIsRead()).isFalse();
        });
        verify(websocket).sendUserNotification("one@example.com");
        verify(websocket).sendUserNotification("two@example.com");
        verify(websocket).sendUserNotification("alex@example.com");
        verify(users).findActiveUsersByRoleName(Role.RoleName.ROLE_NURSE);
    }

    private User user(Long id, String name, String email) {
        User user = new User();
        user.setId(id);
        user.setFullName(name);
        user.setEmail(email);
        return user;
    }
}
