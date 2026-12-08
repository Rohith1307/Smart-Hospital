package com.medicore.repository;

import com.medicore.entity.VitalSigns;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VitalSignsRepository extends JpaRepository<VitalSigns, Long> {
    List<VitalSigns> findByPatientIdOrderByRecordedAtDesc(Long patientId);
    java.util.Optional<VitalSigns> findFirstByPatientIdOrderByRecordedAtDesc(Long patientId);
}
