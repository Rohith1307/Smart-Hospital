package com.medicore.dto.response;
public class DashboardStatsResponse {
    private Long totalPatients,todayAppointments,pendingAssessments,criticalPatients,highPriorityPatients,completedConsultations,totalIntakes,pendingVitals,assignedPatients,queueWaiting,queueInProgress,queueCritical,queueHigh,queueModerate,queueLow,upcomingAppointments,totalTriageSubmissions,unreadNotifications;
    public DashboardStatsResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final DashboardStatsResponse r=new DashboardStatsResponse();
        public Builder totalPatients(Long v){r.totalPatients=v;return this;}
        public Builder todayAppointments(Long v){r.todayAppointments=v;return this;}
        public Builder pendingAssessments(Long v){r.pendingAssessments=v;return this;}
        public Builder criticalPatients(Long v){r.criticalPatients=v;return this;}
        public Builder highPriorityPatients(Long v){r.highPriorityPatients=v;return this;}
        public Builder completedConsultations(Long v){r.completedConsultations=v;return this;}
        public Builder upcomingAppointments(Long v){r.upcomingAppointments=v;return this;}
        public Builder totalTriageSubmissions(Long v){r.totalTriageSubmissions=v;return this;}
        public Builder unreadNotifications(Long v){r.unreadNotifications=v;return this;}
        public Builder assignedPatients(Long v){r.assignedPatients=v;return this;}
        public DashboardStatsResponse build(){return r;}
    }
    public Long getTotalPatients(){return totalPatients;} public Long getTodayAppointments(){return todayAppointments;}
    public Long getPendingAssessments(){return pendingAssessments;} public Long getCriticalPatients(){return criticalPatients;}
    public Long getHighPriorityPatients(){return highPriorityPatients;} public Long getCompletedConsultations(){return completedConsultations;}
    public Long getUpcomingAppointments(){return upcomingAppointments;} public Long getTotalTriageSubmissions(){return totalTriageSubmissions;}
    public Long getUnreadNotifications(){return unreadNotifications;}
    public Long getAssignedPatients(){return assignedPatients;}
}
