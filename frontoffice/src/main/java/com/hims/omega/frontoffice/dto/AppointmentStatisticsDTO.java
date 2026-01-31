package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.AppointmentStatus;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for appointment statistics and analytics
 * Requirements: 5.2
 */
public class AppointmentStatisticsDTO {
    
    private LocalDateTime reportDate;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer totalAppointments;
    private Integer scheduledAppointments;
    private Integer completedAppointments;
    private Integer cancelledAppointments;
    private Integer noShowAppointments;
    private Double completionRate;
    private Double cancellationRate;
    private Double noShowRate;
    private Map<AppointmentStatus, Integer> statusBreakdown;
    private Map<String, Integer> doctorAppointmentCounts;
    private Map<String, Integer> hourlyDistribution;
    private Integer averageAppointmentsPerDay;
    
    // Constructors
    public AppointmentStatisticsDTO() {
        this.reportDate = LocalDateTime.now();
    }
    
    public AppointmentStatisticsDTO(LocalDateTime startDate, LocalDateTime endDate) {
        this();
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Getters and Setters
    public LocalDateTime getReportDate() {
        return reportDate;
    }
    
    public void setReportDate(LocalDateTime reportDate) {
        this.reportDate = reportDate;
    }
    
    public LocalDateTime getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }
    
    public LocalDateTime getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    
    public Integer getTotalAppointments() {
        return totalAppointments;
    }
    
    public void setTotalAppointments(Integer totalAppointments) {
        this.totalAppointments = totalAppointments;
    }
    
    public Integer getScheduledAppointments() {
        return scheduledAppointments;
    }
    
    public void setScheduledAppointments(Integer scheduledAppointments) {
        this.scheduledAppointments = scheduledAppointments;
    }
    
    public Integer getCompletedAppointments() {
        return completedAppointments;
    }
    
    public void setCompletedAppointments(Integer completedAppointments) {
        this.completedAppointments = completedAppointments;
    }
    
    public Integer getCancelledAppointments() {
        return cancelledAppointments;
    }
    
    public void setCancelledAppointments(Integer cancelledAppointments) {
        this.cancelledAppointments = cancelledAppointments;
    }
    
    public Integer getNoShowAppointments() {
        return noShowAppointments;
    }
    
    public void setNoShowAppointments(Integer noShowAppointments) {
        this.noShowAppointments = noShowAppointments;
    }
    
    public Double getCompletionRate() {
        return completionRate;
    }
    
    public void setCompletionRate(Double completionRate) {
        this.completionRate = completionRate;
    }
    
    public Double getCancellationRate() {
        return cancellationRate;
    }
    
    public void setCancellationRate(Double cancellationRate) {
        this.cancellationRate = cancellationRate;
    }
    
    public Double getNoShowRate() {
        return noShowRate;
    }
    
    public void setNoShowRate(Double noShowRate) {
        this.noShowRate = noShowRate;
    }
    
    public Map<AppointmentStatus, Integer> getStatusBreakdown() {
        return statusBreakdown;
    }
    
    public void setStatusBreakdown(Map<AppointmentStatus, Integer> statusBreakdown) {
        this.statusBreakdown = statusBreakdown;
    }
    
    public Map<String, Integer> getDoctorAppointmentCounts() {
        return doctorAppointmentCounts;
    }
    
    public void setDoctorAppointmentCounts(Map<String, Integer> doctorAppointmentCounts) {
        this.doctorAppointmentCounts = doctorAppointmentCounts;
    }
    
    public Map<String, Integer> getHourlyDistribution() {
        return hourlyDistribution;
    }
    
    public void setHourlyDistribution(Map<String, Integer> hourlyDistribution) {
        this.hourlyDistribution = hourlyDistribution;
    }
    
    public Integer getAverageAppointmentsPerDay() {
        return averageAppointmentsPerDay;
    }
    
    public void setAverageAppointmentsPerDay(Integer averageAppointmentsPerDay) {
        this.averageAppointmentsPerDay = averageAppointmentsPerDay;
    }
}