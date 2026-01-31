package com.hims.omega.frontoffice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "bills")
public class Bill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bill_id")
    private Long billId;
    
    @NotNull(message = "Patient is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;
    
    @NotNull(message = "Consultation fee is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Consultation fee must be positive")
    @Digits(integer = 10, fraction = 2, message = "Consultation fee must have at most 2 decimal places")
    @Column(name = "consultation_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal consultationFee;
    
    @DecimalMin(value = "0.0", message = "Procedure fee must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Procedure fee must have at most 2 decimal places")
    @Column(name = "procedure_fee", precision = 12, scale = 2)
    private BigDecimal procedureFee = BigDecimal.ZERO;
    
    @DecimalMin(value = "0.0", message = "Lab test fee must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Lab test fee must have at most 2 decimal places")
    @Column(name = "lab_test_fee", precision = 12, scale = 2)
    private BigDecimal labTestFee = BigDecimal.ZERO;
    
    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount;
    
    @DecimalMin(value = "0.0", message = "Paid amount must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Paid amount must have at most 2 decimal places")
    @Column(name = "paid_amount", precision = 12, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;
    
    @NotNull(message = "Payment status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;
    
    @NotNull(message = "Bill date is required")
    @Column(name = "bill_date", nullable = false)
    private LocalDateTime billDate;
    
    @Column(name = "due_date")
    private LocalDateTime dueDate;
    
    @Column(name = "payment_date")
    private LocalDateTime paymentDate;
    
    @Size(max = 50, message = "Payment method must not exceed 50 characters")
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;
    
    @Size(max = 255, message = "Notes must not exceed 255 characters")
    @Column(name = "notes")
    private String notes;
    
    // Constructors
    public Bill() {
        this.paymentStatus = PaymentStatus.PENDING;
        this.billDate = LocalDateTime.now();
        this.dueDate = LocalDateTime.now().plusDays(30); // Default 30 days due date
    }
    
    public Bill(Patient patient, Appointment appointment, BigDecimal consultationFee) {
        this();
        this.patient = patient;
        this.appointment = appointment;
        this.consultationFee = consultationFee;
        calculateTotalAmount();
    }
    
    public Bill(Patient patient, BigDecimal consultationFee, BigDecimal procedureFee, BigDecimal labTestFee) {
        this();
        this.patient = patient;
        this.consultationFee = consultationFee;
        this.procedureFee = procedureFee != null ? procedureFee : BigDecimal.ZERO;
        this.labTestFee = labTestFee != null ? labTestFee : BigDecimal.ZERO;
        calculateTotalAmount();
    }
    
    // Financial calculation methods
    public void calculateTotalAmount() {
        BigDecimal consultation = this.consultationFee != null ? this.consultationFee : BigDecimal.ZERO;
        BigDecimal procedure = this.procedureFee != null ? this.procedureFee : BigDecimal.ZERO;
        BigDecimal labTest = this.labTestFee != null ? this.labTestFee : BigDecimal.ZERO;
        
        this.totalAmount = consultation.add(procedure).add(labTest).setScale(2, RoundingMode.HALF_UP);
        updatePaymentStatus();
    }
    
    public BigDecimal getRemainingAmount() {
        BigDecimal total = this.totalAmount != null ? this.totalAmount : BigDecimal.ZERO;
        BigDecimal paid = this.paidAmount != null ? this.paidAmount : BigDecimal.ZERO;
        return total.subtract(paid).setScale(2, RoundingMode.HALF_UP);
    }
    
    public void addPayment(BigDecimal paymentAmount) {
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        
        BigDecimal remaining = getRemainingAmount();
        if (paymentAmount.compareTo(remaining) > 0) {
            throw new IllegalArgumentException("Payment amount cannot exceed remaining balance");
        }
        
        this.paidAmount = this.paidAmount.add(paymentAmount);
        updatePaymentStatus();
        
        if (this.paymentStatus == PaymentStatus.PAID) {
            this.paymentDate = LocalDateTime.now();
        }
    }
    
    private void updatePaymentStatus() {
        if (this.totalAmount == null || this.paidAmount == null) {
            this.paymentStatus = PaymentStatus.PENDING;
            return;
        }
        
        int comparison = this.paidAmount.compareTo(this.totalAmount);
        
        if (comparison == 0) {
            this.paymentStatus = PaymentStatus.PAID;
        } else if (comparison > 0) {
            // This shouldn't happen with proper validation, but handle gracefully
            this.paymentStatus = PaymentStatus.PAID;
        } else if (this.paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.paymentStatus = PaymentStatus.PARTIAL;
        } else {
            this.paymentStatus = PaymentStatus.PENDING;
        }
    }
    
    public boolean isFullyPaid() {
        return this.paymentStatus == PaymentStatus.PAID;
    }
    
    public boolean isOverdue() {
        return this.dueDate != null && 
               LocalDateTime.now().isAfter(this.dueDate) && 
               !isFullyPaid();
    }
    
    public void markAsCancelled() {
        this.paymentStatus = PaymentStatus.CANCELLED;
    }
    
    public void processRefund(BigDecimal refundAmount) {
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be positive");
        }
        
        if (refundAmount.compareTo(this.paidAmount) > 0) {
            throw new IllegalArgumentException("Refund amount cannot exceed paid amount");
        }
        
        this.paidAmount = this.paidAmount.subtract(refundAmount);
        this.paymentStatus = PaymentStatus.REFUNDED;
    }
    
    // Getters and Setters
    public Long getBillId() {
        return billId;
    }
    
    public void setBillId(Long billId) {
        this.billId = billId;
    }
    
    public Patient getPatient() {
        return patient;
    }
    
    public void setPatient(Patient patient) {
        this.patient = patient;
    }
    
    public Appointment getAppointment() {
        return appointment;
    }
    
    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }
    
    public BigDecimal getConsultationFee() {
        return consultationFee;
    }
    
    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
        calculateTotalAmount();
    }
    
    public BigDecimal getProcedureFee() {
        return procedureFee;
    }
    
    public void setProcedureFee(BigDecimal procedureFee) {
        this.procedureFee = procedureFee != null ? procedureFee : BigDecimal.ZERO;
        calculateTotalAmount();
    }
    
    public BigDecimal getLabTestFee() {
        return labTestFee;
    }
    
    public void setLabTestFee(BigDecimal labTestFee) {
        this.labTestFee = labTestFee != null ? labTestFee : BigDecimal.ZERO;
        calculateTotalAmount();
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
        this.paidAmount = paidAmount != null ? paidAmount : BigDecimal.ZERO;
        updatePaymentStatus();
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
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bill bill = (Bill) o;
        return Objects.equals(billId, bill.billId) &&
               Objects.equals(patient, bill.patient) &&
               Objects.equals(appointment, bill.appointment) &&
               Objects.equals(billDate, bill.billDate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(billId, patient, appointment, billDate);
    }
    
    @Override
    public String toString() {
        return "Bill{" +
                "billId=" + billId +
                ", patient=" + (patient != null ? patient.getName() : null) +
                ", totalAmount=" + totalAmount +
                ", paidAmount=" + paidAmount +
                ", paymentStatus=" + paymentStatus +
                ", billDate=" + billDate +
                '}';
    }
}