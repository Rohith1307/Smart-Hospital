package com.medicore.repository;

import com.medicore.entity.ConsultationNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultationNoteRepository extends JpaRepository<ConsultationNote, Long> {
    List<ConsultationNote> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<ConsultationNote> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
    List<ConsultationNote> findByPatientIdAndIsPrivateFalseOrderByCreatedAtDesc(Long patientId);
}
