package com.medicore.repository;

import com.medicore.entity.PatientQueue;
import com.medicore.entity.TriageAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientQueueRepository extends JpaRepository<PatientQueue, Long> {

    List<PatientQueue> findByStatusInOrderByUrgencyLevelAscCreatedAtAsc(
            List<PatientQueue.QueueStatus> statuses);

    List<PatientQueue> findByAssignedDoctorIdAndStatusIn(
            Long doctorId, List<PatientQueue.QueueStatus> statuses);

    Optional<PatientQueue> findByTriageAssessmentId(Long triageId);

    @Query("SELECT MAX(q.position) FROM PatientQueue q WHERE q.status IN ('WAITING','CALLED','IN_PROGRESS')")
    Optional<Integer> findMaxActivePosition();

    long countByStatus(PatientQueue.QueueStatus status);

    long countByUrgencyLevel(TriageAssessment.UrgencyLevel level);
}
