package com.example.androidProjee.dto;

import java.util.List;

public class FullDashboardDTO {

    private UserStats userStats;

    private GlobalSensorStats globalSensorStats;

    private List<OrganizationAnalysis> organizationBreakdown;

    public FullDashboardDTO(UserStats userStats, GlobalSensorStats globalSensorStats, List<OrganizationAnalysis> organizationBreakdown) {
        this.userStats = userStats;
        this.globalSensorStats = globalSensorStats;
        this.organizationBreakdown = organizationBreakdown;
    }

    public UserStats getUserStats() { return userStats; }
    public GlobalSensorStats getGlobalSensorStats() { return globalSensorStats; }
    public List<OrganizationAnalysis> getOrganizationBreakdown() { return organizationBreakdown; }



    public static class UserStats {
        private long totalUsers;
        private long adminCount;
        private long managerCount;
        private long personnelCount;

        public UserStats(long totalUsers, long adminCount, long managerCount, long personnelCount) {
            this.totalUsers = totalUsers;
            this.adminCount = adminCount;
            this.managerCount = managerCount;
            this.personnelCount = personnelCount;
        }
        public long getTotalUsers() { return totalUsers; }
        public long getAdminCount() { return adminCount; }
        public long getManagerCount() { return managerCount; }
        public long getPersonnelCount() { return personnelCount; }
    }

    public static class GlobalSensorStats {
        private long totalSensors;
        private long activeSensors;
        private long passiveSensors;
        private int systemHealthScore; // %0 ile %100 arası sağlık puanı

        public GlobalSensorStats(long totalSensors, long activeSensors, long passiveSensors, int systemHealthScore) {
            this.totalSensors = totalSensors;
            this.activeSensors = activeSensors;
            this.passiveSensors = passiveSensors;
            this.systemHealthScore = systemHealthScore;
        }
        public long getTotalSensors() { return totalSensors; }
        public long getActiveSensors() { return activeSensors; }
        public long getPassiveSensors() { return passiveSensors; }
        public int getSystemHealthScore() { return systemHealthScore; }
    }

    public static class OrganizationAnalysis {
        private int organizationId;
        private String organizationName;
        private long totalSensors;
        private long activeSensors;
        private long passiveSensors;
        private String status;

        public OrganizationAnalysis(int organizationId, String organizationName, long totalSensors, long activeSensors) {
            this.organizationId = organizationId;
            this.organizationName = organizationName;
            this.totalSensors = totalSensors;
            this.activeSensors = activeSensors;
            this.passiveSensors = totalSensors - activeSensors;

            if (totalSensors == 0) this.status = "Veri Yok";
            else if ((double)activeSensors / totalSensors > 0.8) this.status = "Mükemmel";
            else if ((double)activeSensors / totalSensors > 0.5) this.status = "İyi";
            else this.status = "Riskli";
        }

        public int getOrganizationId() { return organizationId; }
        public String getOrganizationName() { return organizationName; }
        public long getTotalSensors() { return totalSensors; }
        public long getActiveSensors() { return activeSensors; }
        public long getPassiveSensors() { return passiveSensors; }
        public String getStatus() { return status; }
    }
}