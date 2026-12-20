package com.medicore.service;

import com.medicore.dto.response.QueueResponse;
import com.medicore.entity.PatientQueue;
import com.medicore.entity.User;
import com.medicore.exception.ConflictException;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.PatientQueueRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NurseServiceAssignmentTest {
    private final UserDetailsImpl nurse = new UserDetailsImpl(7L, "Nurse", "nurse@example.com", "", List.of());

    @Test
    void claimingActiveEntryAssignsNurseAndBroadcasts() {
        PatientQueue entry = new PatientQueue();
        User patient = new User(); patient.setId(19L); entry.setPatient(patient);
        User nurseUser = new User(); nurseUser.setId(7L); entry.setStatus(PatientQueue.QueueStatus.WAITING);
        AtomicInteger saves = new AtomicInteger();
        AtomicInteger broadcasts = new AtomicInteger();
        NurseService service = service(entry, nurseUser, saves, broadcasts);

        service.claimQueueEntry(3L, nurse);

        assertThat(entry.getAssignedNurse()).isSameAs(nurseUser);
        assertThat(saves.get()).isEqualTo(1);
        assertThat(broadcasts.get()).isEqualTo(1);
    }

    @Test
    void anotherNurseCannotClaimOrReleaseAssignment() {
        PatientQueue entry = new PatientQueue();
        User other = new User(); other.setId(8L); entry.setAssignedNurse(other);
        AtomicInteger saves = new AtomicInteger();
        NurseService service = service(entry, other, saves, new AtomicInteger());

        assertThatThrownBy(() -> service.claimQueueEntry(3L, nurse)).isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> service.releaseQueueEntry(3L, nurse)).isInstanceOf(ConflictException.class);
        assertThat(saves.get()).isZero();
    }

    @Test
    void completedEntryCannotBeClaimed() {
        PatientQueue entry = new PatientQueue();
        entry.setStatus(PatientQueue.QueueStatus.COMPLETED);
        NurseService service = service(entry, new User(), new AtomicInteger(), new AtomicInteger());
        assertThatThrownBy(() -> service.claimQueueEntry(3L, nurse)).isInstanceOf(ConflictException.class);
    }

    @Test
    void finishingNursingCareKeepsClinicalQueueActiveAndPreventsReclaim() {
        PatientQueue entry = new PatientQueue();
        User patient = new User(); patient.setId(19L); entry.setPatient(patient);
        User nurseUser = new User(); nurseUser.setId(7L); entry.setAssignedNurse(nurseUser);
        entry.setStatus(PatientQueue.QueueStatus.CALLED);
        AtomicInteger saves = new AtomicInteger();
        AtomicInteger broadcasts = new AtomicInteger();
        NurseService service = service(entry, nurseUser, saves, broadcasts);

        service.completeNursingCare(3L, nurse);

        assertThat(entry.getNursingCompletedAt()).isNotNull();
        assertThat(entry.getStatus()).isEqualTo(PatientQueue.QueueStatus.CALLED);
        assertThat(entry.getAssignedNurse()).isSameAs(nurseUser);
        assertThat(saves.get()).isEqualTo(1);
        assertThat(broadcasts.get()).isEqualTo(1);
        assertThatThrownBy(() -> service.releaseQueueEntry(3L, nurse)).isInstanceOf(ConflictException.class);
    }

    @Test
    void completedPatientHistoryUsesOnlyTheSignedInNurseAndListsEachPatientOnce() {
        User patient = new User(); patient.setId(19L); patient.setFullName("Alex Johnson");
        PatientQueue recent = new PatientQueue(); recent.setPatient(patient);
        recent.setNursingCompletedAt(LocalDateTime.of(2026, 12, 19, 10, 0));
        PatientQueue older = new PatientQueue(); older.setPatient(patient);
        older.setNursingCompletedAt(LocalDateTime.of(2026, 12, 18, 10, 0));
        PatientQueueRepository queue = (PatientQueueRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{PatientQueueRepository.class}, (proxy, method, args) -> {
                    assertThat(method.getName()).isEqualTo("findByAssignedNurseIdAndNursingCompletedAtIsNotNullOrderByNursingCompletedAtDesc");
                    assertThat(args[0]).isEqualTo(7L);
                    return List.of(recent, older);
                });
        NurseService service = new NurseService(null, null, null, null, null, null, queue, null, null, null);

        assertThat(service.getMyCompletedPatients(nurse)).hasSize(1)
                .first().extracting("patientId", "patientName", "lastCaredAt")
                .containsExactly(19L, "Alex Johnson", recent.getNursingCompletedAt());
    }

    private NurseService service(PatientQueue entry, User nurseUser, AtomicInteger saves, AtomicInteger broadcasts) {
        PatientQueueRepository queue = (PatientQueueRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{PatientQueueRepository.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "findByIdForUpdate" -> Optional.of(entry);
                    case "save" -> { saves.incrementAndGet(); yield entry; }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        UserRepository users = (UserRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{UserRepository.class}, (proxy, method, args) -> nurseUser);
        AuditLogRepository audit = (AuditLogRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{AuditLogRepository.class}, (proxy, method, args) -> args[0]);
        DoctorService doctor = new DoctorService(null, null, null, null, null, null, null, null, null, null, null) {
            @Override public List<QueueResponse> getActiveQueue() { return List.of(); }
            @Override public QueueResponse toQueueResponse(PatientQueue q) { return new QueueResponse(); }
        };
        QueueWebSocketService websocket = new QueueWebSocketService(null) {
            @Override public void broadcastQueueUpdate(List<QueueResponse> activeQueue) { broadcasts.incrementAndGet(); }
        };
        return new NurseService(users, null, null, null, audit, websocket, queue, null, doctor, null);
    }
}
