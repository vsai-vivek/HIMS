package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.RegistrationType;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for daily registration reports
 * Requirements: 5.1
 */
public class DailyRegistrationReportDTO {
    
    private LocalDateTime reportDate;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer totalRegistrations;
    private Integer walkInRegistrations;
    private Integer onlineRegistrations;
    private Map<RegistrationType, Integer> registrationTypeBreakdown;
    private Map<String, Integer> genderBreakdown;
    private Map<String, Integer> ageGroupBreakdown;
    private Double averageAge;
    
    // Constructors
    public DailyRegistrationReportDTO() {
        this.reportDate = LocalDateTime.now();
    }
    
    public DailyRegistrationReportDTO(LocalDateTime startDate, LocalDateTime endDate) {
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
    
    public Integer getTotalRegistrations() {
        return totalRegistrations;
    }
    
    public void setTotalRegistrations(Integer totalRegistrations) {
        this.totalRegistrations = totalRegistrations;
    }
    
    public Integer getWalkInRegistrations() {
        return walkInRegistrations;
    }
    
    public void setWalkInRegistrations(Integer walkInRegistrations) {
        this.walkInRegistrations = walkInRegistrations;
    }
    
    public Integer getOnlineRegistrations() {
        return onlineRegistrations;
    }
    
    public void setOnlineRegistrations(Integer onlineRegistrations) {
        this.onlineRegistrations = onlineRegistrations;
    }
    
    public Map<RegistrationType, Integer> getRegistrationTypeBreakdown() {
        return registrationTypeBreakdown;
    }
    
    public void setRegistrationTypeBreakdown(Map<RegistrationType, Integer> registrationTypeBreakdown) {
        this.registrationTypeBreakdown = registrationTypeBreakdown;
    }
    
    public Map<String, Integer> getGenderBreakdown() {
        return genderBreakdown;
    }
    
    public void setGenderBreakdown(Map<String, Integer> genderBreakdown) {
        this.genderBreakdown = genderBreakdown;
    }
    
    public Map<String, Integer> getAgeGroupBreakdown() {
        return ageGroupBreakdown;
    }
    
    public void setAgeGroupBreakdown(Map<String, Integer> ageGroupBreakdown) {
        this.ageGroupBreakdown = ageGroupBreakdown;
    }
    
    public Double getAverageAge() {
        return averageAge;
    }
    
    public void setAverageAge(Double averageAge) {
        this.averageAge = averageAge;
    }
}