package com.medicore.service;

import com.medicore.dto.request.QueueStatusUpdateRequest;
import com.medicore.entity.PatientQueue;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ConflictException;
import com.medicore.repository.DoctorProfileRepository;
import com.medicore.repository.PatientQueueRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DoctorServiceQueueTransitionTest {
    private final UserDetailsImpl doctor = new UserDetailsImpl(7L, "Doctor", "doctor@example.com", "", List.of());

    @Test
    void completedVisitCannotReenterQueue() {
        PatientQueue entry = entry(PatientQueue.QueueStatus.COMPLETED);
        assertThatThrownBy(() -> service(entry, null, null).updateQueueStatus(3L,
                request(PatientQueue.QueueStatus.WAITING, null), doctor))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void waitingVisitCannotSkipDirectlyToCompleted() {
        PatientQueue entry = entry(PatientQueue.QueueStatus.WAITING);
        assertThatThrownBy(() -> service(entry, null, null).updateQueueStatus(3L,
                request(PatientQueue.QueueStatus.COMPLETED, null), doctor))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void patientAccountCannotBeAssignedAsDoctor() {
        PatientQueue entry = entry(PatientQueue.QueueStatus.WAITING);
        User patient = new User(); patient.setId(9L);
        assertThatThrownBy(() -> service(entry, patient, Optional.empty()).updateQueueStatus(3L,
                request(PatientQueue.QueueStatus.WAITING, 9L), doctor))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("valid doctor");
    }

    private PatientQueue entry(PatientQueue.QueueStatus status) {
        PatientQueue entry = new PatientQueue();
        entry.setStatus(status);
        return entry;
    }

    private QueueStatusUpdateRequest request(PatientQueue.QueueStatus status, Long doctorId) {
        QueueStatusUpdateRequest request = new QueueStatusUpdateRequest();
        request.setStatus(status);
        request.setAssignedDoctorId(doctorId);
        return request;
    }

    private DoctorService service(PatientQueue entry, User assignedDoctor, Optional<?> profile) {
        PatientQueueRepository queue = (PatientQueueRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{PatientQueueRepository.class}, (proxy, method, args) -> {
                    if (method.getName().equals("findByIdForUpdate")) return Optional.of(entry);
                    throw new AssertionError("Queue must not be changed");
                });
        UserRepository users = (UserRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{UserRepository.class}, (proxy, method, args) -> Optional.of(assignedDoctor));
        DoctorProfileRepository profiles = (DoctorProfileRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{DoctorProfileRepository.class}, (proxy, method, args) -> profile);
        return new DoctorService(users, profiles, null, null, null, null, queue,
                null, null, null, null);
    }
}
