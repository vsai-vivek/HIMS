package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.Doctor;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for doctor availability information
 * Requirements: 2.3
 */
public class DoctorAvailabilityDTO {
    
    private Long doctorId;
    private String doctorName;
    private String specialization;
    private Boolean isAvailable;
    private List<LocalDateTime> availableSlots;
    private List<AppointmentResponseDTO> todaysAppointments;
    
    // Constructors
    public DoctorAvailabilityDTO() {}
    
    public DoctorAvailabilityDTO(Doctor doctor) {
        this.doctorId = doctor.getDoctorId();
        this.doctorName = doctor.getName();
        this.specialization = doctor.getSpecialization();
        this.isAvailable = doctor.getIsAvailable();
    }
    
    public DoctorAvailabilityDTO(Long doctorId, String doctorName, String specialization,
                               Boolean isAvailable, List<LocalDateTime> availableSlots) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.isAvailable = isAvailable;
        this.availableSlots = availableSlots;
    }
    
    // Getters and Setters
    public Long getDoctorId() {
        return doctorId;
    }
    
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }
    
    public String getDoctorName() {
        return doctorName;
    }
    
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public Boolean getIsAvailable() {
        return isAvailable;
    }
    
    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
    
    public List<LocalDateTime> getAvailableSlots() {
        return availableSlots;
    }
    
    public void setAvailableSlots(List<LocalDateTime> availableSlots) {
        this.availableSlots = availableSlots;
    }
    
    public List<AppointmentResponseDTO> getTodaysAppointments() {
        return todaysAppointments;
    }
    
    public void setTodaysAppointments(List<AppointmentResponseDTO> todaysAppointments) {
        this.todaysAppointments = todaysAppointments;
    }
}