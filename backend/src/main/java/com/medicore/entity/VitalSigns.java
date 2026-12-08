package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "vital_signs", indexes = {
    @Index(name = "idx_vitals_patient", columnList = "patient_id"),
    @Index(name = "idx_vitals_recorded", columnList = "recordedAt")
})
public class VitalSigns {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;

    private Double temperature;
    private Integer heartRate;
    private String bloodPressure;
    private Integer oxygenSaturation;
    private Integer respiratoryRate;
    private Double weight;
    private Double height;
    private Double bmi;

    @Column(length = 50) private String source;
    @Column(columnDefinition = "TEXT") private String notes;
    @Column(nullable = false) private LocalDateTime recordedAt;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public VitalSigns() {}
    public Long getId() { return id; }
    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }
    public User getRecordedBy() { return recordedBy; }
    public void setRecordedBy(User recordedBy) { this.recordedBy = recordedBy; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }
    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
    public Integer getOxygenSaturation() { return oxygenSaturation; }
    public void setOxygenSaturation(Integer v) { this.oxygenSaturation = v; }
    public Integer getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(Integer v) { this.respiratoryRate = v; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }
    public Double getBmi() { return bmi; }
    public void setBmi(Double bmi) { this.bmi = bmi; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final VitalSigns v = new VitalSigns();
        public Builder patient(User x) { v.patient = x; return this; }
        public Builder recordedBy(User x) { v.recordedBy = x; return this; }
        public Builder temperature(Double x) { v.temperature = x; return this; }
        public Builder heartRate(Integer x) { v.heartRate = x; return this; }
        public Builder bloodPressure(String x) { v.bloodPressure = x; return this; }
        public Builder oxygenSaturation(Integer x) { v.oxygenSaturation = x; return this; }
        public Builder respiratoryRate(Integer x) { v.respiratoryRate = x; return this; }
        public Builder weight(Double x) { v.weight = x; return this; }
        public Builder height(Double x) { v.height = x; return this; }
        public Builder bmi(Double x) { v.bmi = x; return this; }
        public Builder source(String x) { v.source = x; return this; }
        public Builder notes(String x) { v.notes = x; return this; }
        public Builder recordedAt(java.time.LocalDateTime x) { v.recordedAt = x; return this; }
        public VitalSigns build() { return v; }
    }
}
