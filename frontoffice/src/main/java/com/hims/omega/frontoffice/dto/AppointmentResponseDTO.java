package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.Appointment;
import com.hims.omega.frontoffice.entity.AppointmentStatus;
import java.time.LocalDateTime;

/**
 * DTO for appointment response data
 * Requirements: 2.1, 2.2, 2.5
 */
public class AppointmentResponseDTO {
    
    private Long appointmentId;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private LocalDateTime appointmentDateTime;
    private AppointmentStatus status;
    private String consultationRoom;
    private String opdToken;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    
    // Constructors
    public AppointmentResponseDTO() {}
    
    public AppointmentResponseDTO(Appointment appointment) {
        this.appointmentId = appointment.getAppointmentId();
        this.patientId = appointment.getPatient().getPatientId();
        this.patientName = appointment.getPatient().getName();
        this.doctorId = appointment.getDoctor().getDoctorId();
        this.doctorName = appointment.getDoctor().getName();
        this.appointmentDateTime = appointment.getAppointmentDateTime();
        this.status = appointment.getStatus();
        this.consultationRoom = appointment.getConsultationRoom();
        this.opdToken = appointment.getOpdToken();
        this.createdDate = appointment.getCreatedDate();
        this.updatedDate = appointment.getUpdatedDate();
    }
    
    // Getters and Setters
    public Long getAppointmentId() {
        return appointmentId;
    }
    
    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }
    
    public Long getPatientId() {
        return patientId;
    }
    
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
    
    public String getPatientName() {
        return patientName;
    }
    
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }
    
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
    
    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }
    
    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = appointmentDateTime;
    }
    
    public AppointmentStatus getStatus() {
        return status;
    }
    
    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }
    
    public String getConsultationRoom() {
        return consultationRoom;
    }
    
    public void setConsultationRoom(String consultationRoom) {
        this.consultationRoom = consultationRoom;
    }
    
    public String getOpdToken() {
        return opdToken;
    }
    
    public void setOpdToken(String opdToken) {
        this.opdToken = opdToken;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
    
    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }
    
    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
}