package com.hims.omega.frontoffice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO for bill creation requests
 * Requirements: 4.1, 4.2
 */
public class BillRequestDTO {
    
    @NotNull(message = "Patient ID is required")
    private Long patientId;
    
    private Long appointmentId;
    
    @NotNull(message = "Consultation fee is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Consultation fee must be positive")
    @Digits(integer = 10, fraction = 2, message = "Consultation fee must have at most 2 decimal places")
    private BigDecimal consultationFee;
    
    @DecimalMin(value = "0.0", message = "Procedure fee must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Procedure fee must have at most 2 decimal places")
    private BigDecimal procedureFee;
    
    @DecimalMin(value = "0.0", message = "Lab test fee must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Lab test fee must have at most 2 decimal places")
    private BigDecimal labTestFee;
    
    @Size(max = 255, message = "Notes must not exceed 255 characters")
    private String notes;
    
    // Constructors
    public BillRequestDTO() {}
    
    public BillRequestDTO(Long patientId, Long appointmentId, BigDecimal consultationFee,
                         BigDecimal procedureFee, BigDecimal labTestFee, String notes) {
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        this.consultationFee = consultationFee;
        this.procedureFee = procedureFee;
        this.labTestFee = labTestFee;
        this.notes = notes;
    }
    
    // Getters and Setters
    public Long getPatientId() {
        return patientId;
    }
    
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
    
    public Long getAppointmentId() {
        return appointmentId;
    }
    
    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }
    
    public BigDecimal getConsultationFee() {
        return consultationFee;
    }
    
    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }
    
    public BigDecimal getProcedureFee() {
        return procedureFee;
    }
    
    public void setProcedureFee(BigDecimal procedureFee) {
        this.procedureFee = procedureFee;
    }
    
    public BigDecimal getLabTestFee() {
        return labTestFee;
    }
    
    public void setLabTestFee(BigDecimal labTestFee) {
        this.labTestFee = labTestFee;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}