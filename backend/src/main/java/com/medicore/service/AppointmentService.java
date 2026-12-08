package com.medicore.service;

import com.medicore.dto.request.AppointmentRequest;
import com.medicore.dto.response.AppointmentResponse;
import com.medicore.entity.*;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository  appointmentRepository;
    private final UserRepository         userRepository;
    private final NotificationRepository notificationRepository;
    private final PatientService         patientService;

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest req, UserDetailsImpl patient) {
        User patientUser = userRepository.getReferenceById(patient.getId());
        User doctor = null;
        if (req.getDoctorId() != null) {
            doctor = userRepository.findById(req.getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", req.getDoctorId()));
        }

        Appointment appt = Appointment.builder()
                .patient(patientUser)
                .doctor(doctor)
                .appointmentDateTime(req.getAppointmentDateTime())
                .specialty(req.getSpecialty())
                .reason(req.getReason())
                .build();
        appointmentRepository.save(appt);

        // Notify patient
        notificationRepository.save(Notification.builder()
                .user(patientUser)
                .title("Appointment Scheduled")
                .message("Your appointment on " + req.getAppointmentDateTime() +
                         (doctor != null ? " with " + doctor.getFullName() : "") + " is confirmed.")
                .type(Notification.NotificationType.APPOINTMENT_REMINDER)
                .build());

        return patientService.toAppointmentResponse(appt);
    }

    @Transactional
    public AppointmentResponse updateStatus(Long apptId,
                                            Appointment.AppointmentStatus newStatus,
                                            UserDetailsImpl currentUser) {
        Appointment appt = appointmentRepository.findById(apptId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", apptId));

        boolean isPatient = appt.getPatient().getId().equals(currentUser.getId());
        boolean isDoctor  = appt.getDoctor() != null && appt.getDoctor().getId().equals(currentUser.getId());
        boolean isAdmin   = currentUser.getAuthorities().stream()
                                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isPatient && !isDoctor && !isAdmin) {
            throw new AccessDeniedException("Cannot modify this appointment");
        }

        appt.setStatus(newStatus);
        appointmentRepository.save(appt);
        return patientService.toAppointmentResponse(appt);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(UserDetailsImpl doctor) {
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateTimeAsc(doctor.getId())
                .stream().map(patientService::toAppointmentResponse).collect(Collectors.toList());
    }
}
