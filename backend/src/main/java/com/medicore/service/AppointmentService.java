package com.medicore.service;

import com.medicore.dto.request.AppointmentRequest;
import com.medicore.dto.response.AppointmentResponse;
import com.medicore.entity.*;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.*;
import com.medicore.websocket.QueueWebSocketService;
import com.medicore.security.UserDetailsImpl;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final NotificationRepository notificationRepository;
    private final PatientService patientService;
    private final QueueWebSocketService wsService;

    public AppointmentService(AppointmentRepository a, UserRepository u, DoctorProfileRepository dp, NotificationRepository n,
                              PatientService p, QueueWebSocketService ws) {
        this.appointmentRepository=a; this.userRepository=u; this.doctorProfileRepository=dp; this.notificationRepository=n;
        this.patientService=p; this.wsService=ws;
    }

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest req, UserDetailsImpl patient) {
        User patientUser = userRepository.getReferenceById(patient.getId());
        User doctor = null;
        if (req.getDoctorId() != null) {
            doctor = userRepository.findById(req.getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor","id",req.getDoctorId()));
            DoctorProfile profile = doctorProfileRepository.findByUserId(req.getDoctorId())
                    .orElseThrow(() -> new BadRequestException("Please select a valid doctor"));
            if (!Boolean.TRUE.equals(doctor.getEnabled()) || !Boolean.TRUE.equals(profile.getAvailable())) {
                throw new BadRequestException("This doctor is not available for appointments");
            }
        }
        Appointment appt = Appointment.builder().patient(patientUser).doctor(doctor)
                .appointmentDateTime(req.getAppointmentDateTime())
                .specialty(req.getSpecialty()).reason(req.getReason()).build();
        appointmentRepository.save(appt);

        final User docFinal = doctor;
        Notification notif = Notification.builder().user(patientUser)
                .title("Appointment Scheduled")
                .message("Your appointment on "+req.getAppointmentDateTime()
                        +(docFinal!=null?" with "+docFinal.getFullName():"")+" is confirmed.")
                .type(Notification.NotificationType.APPOINTMENT_REMINDER).build();
        notificationRepository.save(notif);
        wsService.sendUserNotification(patientUser.getEmail());
        return patientService.toAppointmentResponse(appt);
    }

    @Transactional
    public AppointmentResponse updateStatus(Long apptId, Appointment.AppointmentStatus newStatus, UserDetailsImpl cu) {
        Appointment appt = appointmentRepository.findById(apptId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment","id",apptId));
        boolean isPatient = appt.getPatient().getId().equals(cu.getId());
        boolean isDoctor = appt.getDoctor()!=null && appt.getDoctor().getId().equals(cu.getId());
        boolean isAdmin = cu.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isPatient && !isDoctor && !isAdmin) throw new AccessDeniedException("Cannot modify this appointment");
        appt.setStatus(newStatus);
        appointmentRepository.save(appt);
        return patientService.toAppointmentResponse(appt);
    }

    @Transactional(readOnly=true)
    public List<AppointmentResponse> getDoctorAppointments(UserDetailsImpl doctor) {
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateTimeAsc(doctor.getId())
                .stream().map(patientService::toAppointmentResponse).collect(Collectors.toList());
    }
}
