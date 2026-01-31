package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.Bill;
import com.hims.omega.frontoffice.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for bill response data
 * Requirements: 4.1, 4.2, 4.3, 4.5
 */
public class BillResponseDTO {
    
    private Long billId;
    private Long patientId;
    private String patientName;
    private Long appointmentId;
    private BigDecimal consultationFee;
    private BigDecimal procedureFee;
    private BigDecimal labTestFee;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private PaymentStatus paymentStatus;
    private LocalDateTime billDate;
    private LocalDateTime dueDate;
    private LocalDateTime paymentDate;
    private String paymentMethod;
    private String notes;
    private boolean isOverdue;
    
    // Constructors
    public BillResponseDTO() {}
    
    public BillResponseDTO(Bill bill) {
        this.billId = bill.getBillId();
        this.patientId = bill.getPatient().getPatientId();
        this.patientName = bill.getPatient().getName();
        this.appointmentId = bill.getAppointment() != null ? bill.getAppointment().getAppointmentId() : null;
        this.consultationFee = bill.getConsultationFee();
        this.procedureFee = bill.getProcedureFee();
        this.labTestFee = bill.getLabTestFee();
        this.totalAmount = bill.getTotalAmount();
        this.paidAmount = bill.getPaidAmount();
        this.remainingAmount = bill.getRemainingAmount();
        this.paymentStatus = bill.getPaymentStatus();
        this.billDate = bill.getBillDate();
        this.dueDate = bill.getDueDate();
        this.paymentDate = bill.getPaymentDate();
        this.paymentMethod = bill.getPaymentMethod();
        this.notes = bill.getNotes();
        this.isOverdue = bill.isOverdue();
    }
    
    // Getters and Setters
    public Long getBillId() {
        return billId;
    }
    
    public void setBillId(Long billId) {
        this.billId = billId;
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
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getPaidAmount() {
        return paidAmount;
    }
    
    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }
    
    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }
    
    public void setRemainingAmount(BigDecimal remainingAmount) {
        this.remainingAmount = remainingAmount;
    }
    
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public LocalDateTime getBillDate() {
        return billDate;
    }
    
    public void setBillDate(LocalDateTime billDate) {
        this.billDate = billDate;
    }
    
    public LocalDateTime getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
    
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public boolean isOverdue() {
        return isOverdue;
    }
    
    public void setOverdue(boolean overdue) {
        isOverdue = overdue;
    }
}