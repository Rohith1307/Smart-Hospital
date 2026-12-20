package com.medicore.service;

import com.medicore.entity.PatientQueue;
import com.medicore.repository.PatientQueueRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PatientServiceAccessTest {
    @Test
    void nurseCanReadOnlyAnActivelyAssignedPatient() {
        PatientService service = serviceWithAssignment(18L, 7L, false);
        UserDetailsImpl nurse = user(7L, "ROLE_NURSE");

        assertThatCode(() -> service.requirePatientAccess(18L, nurse)).doesNotThrowAnyException();
        assertThatThrownBy(() -> service.requirePatientAccess(19L, nurse))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void nurseCanReadTheirOwnCompletedPatientButNotAnotherNursesPatient() {
        PatientService service = serviceWithAssignment(18L, 7L, true);

        assertThatCode(() -> service.requirePatientAccess(18L, user(7L, "ROLE_NURSE")))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> service.requirePatientAccess(18L, user(8L, "ROLE_NURSE")))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.requirePatientAccess(19L, user(7L, "ROLE_NURSE")))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void doctorsAndAdminsCanUseSharedPatientRecords() {
        PatientService service = serviceWithAssignment(18L, 7L, false);

        assertThatCode(() -> service.requirePatientAccess(19L, user(8L, "ROLE_DOCTOR")))
                .doesNotThrowAnyException();
        assertThatCode(() -> service.requirePatientAccess(19L, user(9L, "ROLE_ADMIN")))
                .doesNotThrowAnyException();
    }

    private PatientService serviceWithAssignment(Long patientId, Long nurseId, boolean completed) {
        PatientQueueRepository queue = (PatientQueueRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{PatientQueueRepository.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("existsByPatientIdAndAssignedNurseIdAndNursingCompletedAtIsNotNull"))
                        return completed && patientId.equals(args[0]) && nurseId.equals(args[1]);
                    assertThat(method.getName()).isEqualTo("existsByPatientIdAndAssignedNurseIdAndStatusIn");
                    @SuppressWarnings("unchecked")
                    List<PatientQueue.QueueStatus> statuses = (List<PatientQueue.QueueStatus>) args[2];
                    assertThat(statuses).contains(PatientQueue.QueueStatus.WAITING,
                            PatientQueue.QueueStatus.CALLED, PatientQueue.QueueStatus.IN_PROGRESS)
                            .doesNotContain(PatientQueue.QueueStatus.COMPLETED);
                    return !completed && patientId.equals(args[0]) && nurseId.equals(args[1]);
                });
        return new PatientService(null, null, null, null, null, null, null, queue);
    }

    private UserDetailsImpl user(Long id, String role) {
        return new UserDetailsImpl(id, "Staff", "staff@example.com", "",
                List.of(new SimpleGrantedAuthority(role)));
    }
}
