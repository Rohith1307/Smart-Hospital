package com.medicore.repository;

import com.medicore.entity.TriageAssessment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TriageAssessmentRepository extends JpaRepository<TriageAssessment, Long> {

    List<TriageAssessment> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    Page<TriageAssessment> findByStatusOrderByCreatedAtDesc(
            TriageAssessment.AssessmentStatus status, Pageable pageable);

    Page<TriageAssessment> findByUrgencyLevelOrderByCreatedAtDesc(
            TriageAssessment.UrgencyLevel level, Pageable pageable);

    long countByStatus(TriageAssessment.AssessmentStatus status);
}
