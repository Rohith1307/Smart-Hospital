package com.medicore.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DashboardStatsResponse {

    // Doctor stats
    private Long totalPatients;
    private Long todayAppointments;
    private Long pendingAssessments;
    private Long criticalPatients;
    private Long highPriorityPatients;
    private Long completedConsultations;

    // Nurse stats
    private Long totalIntakes;
    private Long pendingVitals;
    private Long assignedPatients;

    // Queue stats
    private Long queueWaiting;
    private Long queueInProgress;
    private Long queueCritical;
    private Long queueHigh;
    private Long queueModerate;
    private Long queueLow;

    // Patient stats
    private Long upcomingAppointments;
    private Long totalTriageSubmissions;
    private Long unreadNotifications;
}
