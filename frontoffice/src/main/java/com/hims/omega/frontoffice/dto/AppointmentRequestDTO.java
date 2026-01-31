package com.hims.omega.frontoffice.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * DTO for appointment creation requests
 * Requirements: 2.1, 2.2
 */
public class AppointmentRequestDTO {
    
    @NotNull(message = "Patient ID is required")
    private Long patientId;
    
    @NotNull(message = "Doctor ID is required")
    private Long doctorId;
    
    @NotNull(message = "Appointment date and time is required")
    @Future(message = "Appointment must be scheduled for a future date and time")
    private LocalDateTime appointmentDateTime;
    
    @Size(max = 50, message = "Consultation room must not exceed 50 characters")
    private String consultationRoom;
    
    // Constructors
    public AppointmentRequestDTO() {}
    
    public AppointmentRequestDTO(Long patientId, Long doctorId, 
                               LocalDateTime appointmentDateTime, String consultationRoom) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDateTime = appointmentDateTime;
        this.consultationRoom = consultationRoom;
    }
    
    // Getters and Setters
    public Long getPatientId() {
        return patientId;
    }
    
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
    
    public Long getDoctorId() {
        return doctorId;
    }
    
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }
    
    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }
    
    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = appointmentDateTime;
    }
    
    public String getConsultationRoom() {
        return consultationRoom;
    }
    
    public void setConsultationRoom(String consultationRoom) {
        this.consultationRoom = consultationRoom;
    }
}