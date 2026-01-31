package com.hims.omega.frontoffice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO for payment processing requests
 * Requirements: 4.3, 4.5
 */
public class PaymentDTO {
    
    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Payment amount must be positive")
    @Digits(integer = 10, fraction = 2, message = "Payment amount must have at most 2 decimal places")
    private BigDecimal paymentAmount;
    
    @NotBlank(message = "Payment method is required")
    @Size(max = 50, message = "Payment method must not exceed 50 characters")
    private String paymentMethod;
    
    @Size(max = 255, message = "Notes must not exceed 255 characters")
    private String notes;
    
    // Constructors
    public PaymentDTO() {}
    
    public PaymentDTO(BigDecimal paymentAmount, String paymentMethod, String notes) {
        this.paymentAmount = paymentAmount;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
    }
    
    // Getters and Setters
    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }
    
    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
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
}