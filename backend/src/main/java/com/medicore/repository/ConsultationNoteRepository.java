package com.medicore.repository;
import com.medicore.entity.ConsultationNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface ConsultationNoteRepository extends JpaRepository<ConsultationNote, Long> {
    List<ConsultationNote> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<ConsultationNote> findByPatientIdAndIsPrivateFalseOrderByCreatedAtDesc(Long patientId);
    List<ConsultationNote> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
    List<ConsultationNote> findByDoctorIdAndHiddenFromDoctorAtIsNullOrderByCreatedAtDesc(Long doctorId);
    List<ConsultationNote> findByPatientIdAndIsPrivateFalseAndHiddenFromPatientAtIsNullOrderByCreatedAtDesc(Long patientId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from ConsultationNote n where n.id = :id")
    Optional<ConsultationNote> findByIdForUpdate(Long id);
    @Modifying
    @Query("update ConsultationNote n set n.hiddenFromDoctorAt = :at where n.doctor.id = :doctorId and n.hiddenFromDoctorAt is null")
    int hideAllFromDoctor(Long doctorId, LocalDateTime at);
    @Modifying
    @Query("update ConsultationNote n set n.hiddenFromPatientAt = :at where n.patient.id = :patientId and n.isPrivate = false and n.hiddenFromPatientAt is null")
    int hideAllFromPatient(Long patientId, LocalDateTime at);
}
