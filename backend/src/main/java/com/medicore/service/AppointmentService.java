package com.medicore.service;

import com.medicore.dto.request.AppointmentRequest;
import com.medicore.dto.request.DoctorAppointmentRequest;
import com.medicore.dto.response.AppointmentResponse;
import com.medicore.entity.*;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ConflictException;
import com.medicore.repository.*;
import com.medicore.websocket.QueueWebSocketService;
import com.medicore.security.UserDetailsImpl;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    private static final List<Appointment.AppointmentStatus> RESERVED_STATUSES = List.of(
            Appointment.AppointmentStatus.SCHEDULED, Appointment.AppointmentStatus.CONFIRMED,
            Appointment.AppointmentStatus.IN_PROGRESS);
    private static final DateTimeFormatter NOTIFICATION_DATE_TIME =
            DateTimeFormatter.ofPattern("d MMM uuuu 'at' h:mm a", Locale.ENGLISH);

    private static String notificationDateTime(LocalDateTime value) {
        return value.format(NOTIFICATION_DATE_TIME);
    }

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
        if (req.getDoctorId() == null) throw new BadRequestException("Select a doctor to book an appointment");
        User doctor = userRepository.findByIdForUpdate(req.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor","id",req.getDoctorId()));
        DoctorProfile profile = doctorProfileRepository.findByUserId(req.getDoctorId())
                .orElseThrow(() -> new BadRequestException("Please select a valid doctor"));
        if (!Boolean.TRUE.equals(doctor.getEnabled()) || !Boolean.TRUE.equals(profile.getAvailable())) {
            throw new BadRequestException("This doctor is not available for appointments");
        }
        String registeredSpecialty = profile.getSpecialty() == null ? null : profile.getSpecialty().trim();
        if (req.getSpecialty() != null && !req.getSpecialty().isBlank()
                && (registeredSpecialty == null || !registeredSpecialty.equalsIgnoreCase(req.getSpecialty().trim()))) {
            throw new BadRequestException("The selected specialty does not match this doctor. Refresh the list and choose again.");
        }
        requireTwoHourGap(doctor.getId(), req.getAppointmentDateTime());
        Appointment appt = Appointment.builder().patient(patientUser).doctor(doctor)
                .appointmentDateTime(req.getAppointmentDateTime())
                .specialty(registeredSpecialty).reason(req.getReason()).build();
        appointmentRepository.save(appt);

        Notification patientNotice = Notification.builder().user(patientUser)
                .title("Appointment Scheduled")
                .message("Your appointment on "+notificationDateTime(req.getAppointmentDateTime())
                        +" with "+doctor.getFullName()+" is scheduled and awaiting confirmation.")
                .resource("appointment", appt.getId())
                .type(Notification.NotificationType.APPOINTMENT_UPDATE).build();
        notificationRepository.save(patientNotice);
        notificationRepository.save(Notification.builder().user(doctor)
                .title("New Appointment")
                .message(patientUser.getFullName()+" requested an appointment on "+notificationDateTime(req.getAppointmentDateTime())+".")
                .resource("appointment", appt.getId())
                .type(Notification.NotificationType.APPOINTMENT_UPDATE).build());
        wsService.sendUserNotification(patientUser.getEmail());
        wsService.sendUserNotification(doctor.getEmail());
        return patientService.toAppointmentResponse(appt);
    }

    @Transactional
    public AppointmentResponse bookForPatient(DoctorAppointmentRequest req, UserDetailsImpl doctor) {
        User doctorUser = userRepository.findByIdForUpdate(doctor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctor.getId()));
        User patient = userRepository.findById(req.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", req.patientId()));
        patientService.requirePatientAccount(patient);
        requireOpenSlot(doctor.getId(), req.appointmentDateTime());
        Appointment appointment = Appointment.builder().patient(patient).doctor(doctorUser)
                .appointmentDateTime(req.appointmentDateTime()).specialty(req.specialty())
                .reason(req.reason()).build();
        appointment.setStatus(Appointment.AppointmentStatus.CONFIRMED);
        appointmentRepository.save(appointment);
        notificationRepository.save(Notification.builder().user(patient)
                .title("Appointment Scheduled")
                .message("Dr. " + doctorUser.getFullName().replaceFirst("^Dr\\.\\s*", "")
                        + " scheduled an appointment for " + notificationDateTime(req.appointmentDateTime()) + ".")
                .resource("appointment", appointment.getId())
                .type(Notification.NotificationType.APPOINTMENT_UPDATE).build());
        wsService.sendUserNotification(patient.getEmail());
        return patientService.toAppointmentResponse(appointment);
    }

    private void requireOpenSlot(Long doctorId, LocalDateTime dateTime) {
        if (appointmentRepository.existsByDoctorIdAndAppointmentDateTimeAndStatusIn(
                doctorId, dateTime, RESERVED_STATUSES))
            throw new ConflictException("This time is already booked for the selected doctor. Choose another time.");
    }

    private void requireTwoHourGap(Long doctorId, LocalDateTime dateTime) {
        if (appointmentRepository.existsByDoctorIdAndAppointmentDateTimeAfterAndAppointmentDateTimeBeforeAndStatusIn(
                doctorId, dateTime.minusHours(2), dateTime.plusHours(2), RESERVED_STATUSES))
            throw new ConflictException("This doctor has an appointment within 2 hours of that time. Choose a time at least 2 hours apart.");
    }

    @Transactional
    public AppointmentResponse updateStatus(Long apptId, Appointment.AppointmentStatus newStatus, UserDetailsImpl cu) {
        Appointment appt = appointmentRepository.findByIdForUpdate(apptId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment","id",apptId));
        boolean isPatient = appt.getPatient().getId().equals(cu.getId());
        boolean isDoctor = appt.getDoctor()!=null && appt.getDoctor().getId().equals(cu.getId());
        boolean isAdmin = cu.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isPatient && !isDoctor && !isAdmin) throw new AccessDeniedException("Cannot modify this appointment");
        if (appt.getStatus() == newStatus) return patientService.toAppointmentResponse(appt);
        if (!isAllowedAppointmentTransition(appt.getStatus(), newStatus))
            throw new ConflictException("This appointment status change is not allowed");
        appt.setStatus(newStatus);
        appointmentRepository.save(appt);
        notificationRepository.save(Notification.builder().user(appt.getPatient())
                .title("Appointment Updated")
                .message("Your appointment on "+notificationDateTime(appt.getAppointmentDateTime())+" is now "+newStatus.name().toLowerCase().replace('_', ' ')+".")
                .resource("appointment", appt.getId())
                .type(Notification.NotificationType.APPOINTMENT_UPDATE).build());
        wsService.sendUserNotification(appt.getPatient().getEmail());
        return patientService.toAppointmentResponse(appt);
    }

    private boolean isAllowedAppointmentTransition(Appointment.AppointmentStatus current,
                                                   Appointment.AppointmentStatus next) {
        return switch (current) {
            case SCHEDULED -> next == Appointment.AppointmentStatus.CONFIRMED
                    || next == Appointment.AppointmentStatus.IN_PROGRESS
                    || next == Appointment.AppointmentStatus.CANCELLED
                    || next == Appointment.AppointmentStatus.NO_SHOW;
            case CONFIRMED -> next == Appointment.AppointmentStatus.IN_PROGRESS
                    || next == Appointment.AppointmentStatus.CANCELLED
                    || next == Appointment.AppointmentStatus.NO_SHOW;
            case IN_PROGRESS -> next == Appointment.AppointmentStatus.COMPLETED;
            case COMPLETED, CANCELLED, NO_SHOW -> false;
        };
    }

    @Transactional(readOnly=true)
    public List<AppointmentResponse> getDoctorAppointments(UserDetailsImpl doctor) {
        return appointmentRepository.findByDoctorIdAndHiddenFromDoctorAtIsNullOrderByAppointmentDateTimeAsc(doctor.getId())
                .stream().map(patientService::toAppointmentResponse).collect(Collectors.toList());
    }
}
