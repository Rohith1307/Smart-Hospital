package com.medicore.repository;
import com.medicore.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Prescription> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
    List<Prescription> findByDoctorIdAndHiddenFromDoctorAtIsNullOrderByCreatedAtDesc(Long doctorId);
    List<Prescription> findByPatientIdAndHiddenFromPatientAtIsNullOrderByCreatedAtDesc(Long patientId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prescription p where p.id = :id")
    Optional<Prescription> findByIdForUpdate(Long id);
    @Modifying
    @Query("update Prescription p set p.hiddenFromDoctorAt = :at where p.doctor.id = :doctorId and p.hiddenFromDoctorAt is null")
    int hideAllFromDoctor(Long doctorId, LocalDateTime at);
    @Modifying
    @Query("update Prescription p set p.hiddenFromPatientAt = :at where p.patient.id = :patientId and p.hiddenFromPatientAt is null")
    int hideAllFromPatient(Long patientId, LocalDateTime at);
}
