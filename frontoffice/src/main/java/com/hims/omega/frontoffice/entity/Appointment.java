package com.hims.omega.frontoffice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "appointments")
public class Appointment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appointment_id")
    private Long appointmentId;
    
    @NotNull(message = "Patient is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
    
    @NotNull(message = "Doctor is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;
    
    @NotNull(message = "Appointment date and time is required")
    @Future(message = "Appointment must be scheduled for a future date and time")
    @Column(name = "appointment_date_time", nullable = false)
    private LocalDateTime appointmentDateTime;
    
    @NotNull(message = "Appointment status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AppointmentStatus status;
    
    @Size(max = 50, message = "Consultation room must not exceed 50 characters")
    @Column(name = "consultation_room", length = 50)
    private String consultationRoom;
    
    @Size(max = 20, message = "OPD token must not exceed 20 characters")
    @Column(name = "opd_token", length = 20, unique = true)
    private String opdToken;
    
    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;
    
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
    
    // Constructors
    public Appointment() {
        this.status = AppointmentStatus.SCHEDULED;
        this.createdDate = LocalDateTime.now();
    }
    
    public Appointment(Patient patient, Doctor doctor, LocalDateTime appointmentDateTime, 
                      String consultationRoom) {
        this();
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDateTime = appointmentDateTime;
        this.consultationRoom = consultationRoom;
    }
    
    // Lifecycle methods
    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = LocalDateTime.now();
    }
    
    // Business methods for appointment lifecycle
    public void scheduleAppointment() {
        if (this.status != AppointmentStatus.SCHEDULED) {
            throw new IllegalStateException("Appointment can only be scheduled from initial state");
        }
        // Additional scheduling logic can be added here
    }
    
    public void startConsultation() {
        if (this.status != AppointmentStatus.SCHEDULED) {
            throw new IllegalStateException("Can only start consultation for scheduled appointments");
        }
        this.status = AppointmentStatus.IN_PROGRESS;
        this.updatedDate = LocalDateTime.now();
    }
    
    public void completeAppointment() {
        if (this.status != AppointmentStatus.IN_PROGRESS) {
            throw new IllegalStateException("Can only complete appointments that are in progress");
        }
        this.status = AppointmentStatus.COMPLETED;
        this.updatedDate = LocalDateTime.now();
    }
    
    public void cancelAppointment() {
        if (this.status == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel completed appointments");
        }
        this.status = AppointmentStatus.CANCELLED;
        this.updatedDate = LocalDateTime.now();
    }
    
    public boolean canBeModified() {
        return this.status == AppointmentStatus.SCHEDULED;
    }
    
    public boolean isActive() {
        return this.status == AppointmentStatus.SCHEDULED || this.status == AppointmentStatus.IN_PROGRESS;
    }
    
    // Getters and Setters
    public Long getAppointmentId() {
        return appointmentId;
    }
    
    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }
    
    public Patient getPatient() {
        return patient;
    }
    
    public void setPatient(Patient patient) {
        this.patient = patient;
    }
    
    public Doctor getDoctor() {
        return doctor;
    }
    
    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Appointment that = (Appointment) o;
        return Objects.equals(appointmentId, that.appointmentId) &&
               Objects.equals(patient, that.patient) &&
               Objects.equals(doctor, that.doctor) &&
               Objects.equals(appointmentDateTime, that.appointmentDateTime);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(appointmentId, patient, doctor, appointmentDateTime);
    }
    
    @Override
    public String toString() {
        return "Appointment{" +
                "appointmentId=" + appointmentId +
                ", patient=" + (patient != null ? patient.getName() : null) +
                ", doctor=" + (doctor != null ? doctor.getName() : null) +
                ", appointmentDateTime=" + appointmentDateTime +
                ", status=" + status +
                ", consultationRoom='" + consultationRoom + '\'' +
                ", opdToken='" + opdToken + '\'' +
                '}';
    }
}