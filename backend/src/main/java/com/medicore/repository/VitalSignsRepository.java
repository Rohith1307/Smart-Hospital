package com.medicore.repository;
import com.medicore.entity.VitalSigns;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface VitalSignsRepository extends JpaRepository<VitalSigns, Long> {
    List<VitalSigns> findByPatientIdOrderByRecordedAtDesc(Long patientId);
    Optional<VitalSigns> findFirstByPatientIdOrderByRecordedAtDesc(Long patientId);
}
