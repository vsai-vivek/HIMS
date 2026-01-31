package com.hims.omega.frontoffice.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO for appointment update requests
 * Requirements: 2.2
 */
public class AppointmentUpdateDTO {
    
    private LocalDateTime appointmentDateTime;
    
    @Size(max = 50, message = "Consultation room must not exceed 50 characters")
    private String consultationRoom;
    
    // Constructors
    public AppointmentUpdateDTO() {}
    
    public AppointmentUpdateDTO(LocalDateTime appointmentDateTime, String consultationRoom) {
        this.appointmentDateTime = appointmentDateTime;
        this.consultationRoom = consultationRoom;
    }
    
    // Getters and Setters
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