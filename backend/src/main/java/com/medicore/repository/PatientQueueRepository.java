package com.medicore.repository;
import com.medicore.entity.PatientQueue;
import com.medicore.entity.TriageAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface PatientQueueRepository extends JpaRepository<PatientQueue, Long> {
    List<PatientQueue> findByStatusInOrderByPositionAsc(List<PatientQueue.QueueStatus> statuses);
    List<PatientQueue> findByAssignedDoctorIdAndStatusIn(Long doctorId, List<PatientQueue.QueueStatus> statuses);
    List<PatientQueue> findByAssignedNurseIdAndStatusInOrderByPositionAsc(
            Long nurseId, List<PatientQueue.QueueStatus> statuses);
    boolean existsByPatientIdAndAssignedNurseIdAndStatusIn(
            Long patientId, Long nurseId, List<PatientQueue.QueueStatus> statuses);
    boolean existsByPatientIdAndAssignedNurseIdAndNursingCompletedAtIsNotNull(Long patientId, Long nurseId);
    List<PatientQueue> findByAssignedNurseIdAndNursingCompletedAtIsNotNullOrderByNursingCompletedAtDesc(Long nurseId);
    Optional<PatientQueue> findByTriageAssessmentId(Long triageId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM PatientQueue q WHERE q.id = :id")
    Optional<PatientQueue> findByIdForUpdate(@Param("id") Long id);
    @Query("SELECT MAX(q.position) FROM PatientQueue q WHERE q.status IN ('WAITING','CALLED','IN_PROGRESS')")
    Optional<Integer> findMaxActivePosition();
    long countByStatus(PatientQueue.QueueStatus status);
    long countByUrgencyLevel(TriageAssessment.UrgencyLevel level);
}
