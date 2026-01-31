package com.hims.omega.frontoffice.service;

import com.hims.omega.frontoffice.entity.Appointment;
import com.hims.omega.frontoffice.entity.Bill;
import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.entity.PaymentStatus;
import com.hims.omega.frontoffice.repository.AppointmentRepository;
import com.hims.omega.frontoffice.repository.BillingRepository;
import com.hims.omega.frontoffice.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BillingService {
    
    private final BillingRepository billingRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    
    // Default service rates (these could be configurable)
    private static final BigDecimal DEFAULT_CONSULTATION_FEE = new BigDecimal("500.00");
    private static final BigDecimal DEFAULT_PROCEDURE_FEE = new BigDecimal("1000.00");
    private static final BigDecimal DEFAULT_LAB_TEST_FEE = new BigDecimal("300.00");
    
    @Autowired
    public BillingService(BillingRepository billingRepository,
                         PatientRepository patientRepository,
                         AppointmentRepository appointmentRepository) {
        this.billingRepository = billingRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }
    
    /**
     * Generate bill for consultation services
     * Requirements: 4.1, 4.4
     */
    public Bill generateConsultationBill(Long patientId, Long appointmentId, 
                                       BigDecimal consultationFee) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + patientId));
        
        Appointment appointment = null;
        if (appointmentId != null) {
            appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + appointmentId));
            
            // Check if bill already exists for this appointment
            Optional<Bill> existingBill = billingRepository.findByAppointment(appointment);
            if (existingBill.isPresent()) {
                throw new IllegalArgumentException("Bill already exists for appointment ID: " + appointmentId);
            }
        }
        
        BigDecimal fee = consultationFee != null ? consultationFee : DEFAULT_CONSULTATION_FEE;
        validateAmount(fee, "Consultation fee");
        
        Bill bill = new Bill(patient, appointment, fee);
        return billingRepository.save(bill);
    }
    
    /**
     * Generate comprehensive bill for multiple services
     * Requirements: 4.1, 4.2
     */
    public Bill generateComprehensiveBill(Long patientId, Long appointmentId,
                                        BigDecimal consultationFee, 
                                        BigDecimal procedureFee, 
                                        BigDecimal labTestFee) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + patientId));
        
        Appointment appointment = null;
        if (appointmentId != null) {
            appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + appointmentId));
            
            // Check if bill already exists for this appointment
            Optional<Bill> existingBill = billingRepository.findByAppointment(appointment);
            if (existingBill.isPresent()) {
                throw new IllegalArgumentException("Bill already exists for appointment ID: " + appointmentId);
            }
        }
        
        // Use default fees if not provided
        BigDecimal consultation = consultationFee != null ? consultationFee : DEFAULT_CONSULTATION_FEE;
        BigDecimal procedure = procedureFee != null ? procedureFee : BigDecimal.ZERO;
        BigDecimal labTest = labTestFee != null ? labTestFee : BigDecimal.ZERO;
        
        validateAmount(consultation, "Consultation fee");
        validateAmount(procedure, "Procedure fee");
        validateAmount(labTest, "Lab test fee");
        
        Bill bill = new Bill(patient, consultation, procedure, labTest);
        bill.setAppointment(appointment);
        
        return billingRepository.save(bill);
    }
    
    /**
     * Process payment for a bill
     * Requirements: 4.3, 4.5
     */
    public Bill processPayment(Long billId, BigDecimal paymentAmount, String paymentMethod) {
        Bill bill = billingRepository.findById(billId)
            .orElseThrow(() -> new IllegalArgumentException("Bill not found with ID: " + billId));
        
        if (bill.getPaymentStatus() == PaymentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot process payment for cancelled bill");
        }
        
        if (bill.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Cannot process payment for refunded bill");
        }
        
        validateAmount(paymentAmount, "Payment amount");
        validatePaymentMethod(paymentMethod);
        
        bill.addPayment(paymentAmount);
        bill.setPaymentMethod(paymentMethod);
        
        return billingRepository.save(bill);
    }
    
    /**
     * Process partial payment
     * Requirements: 4.3, 4.5
     */
    public Bill processPartialPayment(Long billId, BigDecimal partialAmount, String paymentMethod) {
        return processPayment(billId, partialAmount, paymentMethod);
    }
    
    /**
     * Process full payment
     * Requirements: 4.3, 4.5
     */
    public Bill processFullPayment(Long billId, String paymentMethod) {
        Bill bill = billingRepository.findById(billId)
            .orElseThrow(() -> new IllegalArgumentException("Bill not found with ID: " + billId));
        
        BigDecimal remainingAmount = bill.getRemainingAmount();
        return processPayment(billId, remainingAmount, paymentMethod);
    }
    
    /**
     * Update bill with additional charges
     * Requirements: 4.1, 4.2
     */
    public Bill updateBillCharges(Long billId, BigDecimal additionalConsultationFee,
                                BigDecimal additionalProcedureFee, 
                                BigDecimal additionalLabTestFee) {
        Bill bill = billingRepository.findById(billId)
            .orElseThrow(() -> new IllegalArgumentException("Bill not found with ID: " + billId));
        
        if (bill.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Cannot modify charges for fully paid bill");
        }
        
        if (bill.getPaymentStatus() == PaymentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify charges for cancelled bill");
        }
        
        if (additionalConsultationFee != null && additionalConsultationFee.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal newConsultationFee = bill.getConsultationFee().add(additionalConsultationFee);
            bill.setConsultationFee(newConsultationFee);
        }
        
        if (additionalProcedureFee != null && additionalProcedureFee.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal newProcedureFee = bill.getProcedureFee().add(additionalProcedureFee);
            bill.setProcedureFee(newProcedureFee);
        }
        
        if (additionalLabTestFee != null && additionalLabTestFee.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal newLabTestFee = bill.getLabTestFee().add(additionalLabTestFee);
            bill.setLabTestFee(newLabTestFee);
        }
        
        return billingRepository.save(bill);
    }
    
    /**
     * Cancel a bill
     * Requirements: 4.3
     */
    public Bill cancelBill(Long billId) {
        Bill bill = billingRepository.findById(billId)
            .orElseThrow(() -> new IllegalArgumentException("Bill not found with ID: " + billId));
        
        if (bill.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Cannot cancel fully paid bill. Use refund instead.");
        }
        
        bill.markAsCancelled();
        return billingRepository.save(bill);
    }
    
    /**
     * Process refund for a bill
     * Requirements: 4.3
     */
    public Bill processRefund(Long billId, BigDecimal refundAmount) {
        Bill bill = billingRepository.findById(billId)
            .orElseThrow(() -> new IllegalArgumentException("Bill not found with ID: " + billId));
        
        if (bill.getPaymentStatus() != PaymentStatus.PAID && 
            bill.getPaymentStatus() != PaymentStatus.PARTIAL) {
            throw new IllegalStateException("Can only refund paid or partially paid bills");
        }
        
        validateAmount(refundAmount, "Refund amount");
        
        bill.processRefund(refundAmount);
        return billingRepository.save(bill);
    }
    
    /**
     * Get billing history for a patient
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public Page<Bill> getPatientBillingHistory(Long patientId, Pageable pageable) {
        return billingRepository.findBillingHistoryByPatient(patientId, pageable);
    }
    
    /**
     * Get billing history for a patient with status filter
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public List<Bill> getPatientBillingHistoryByStatus(Long patientId, PaymentStatus status) {
        return billingRepository.findBillingHistoryByPatientAndStatus(patientId, status);
    }
    
    /**
     * Get bills by payment status
     * Requirements: 4.3, 4.5
     */
    @Transactional(readOnly = true)
    public Page<Bill> getBillsByPaymentStatus(PaymentStatus status, Pageable pageable) {
        return billingRepository.findByPaymentStatus(status, pageable);
    }
    
    /**
     * Get overdue bills
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public List<Bill> getOverdueBills() {
        return billingRepository.findOverdueBills();
    }
    
    /**
     * Get bills with outstanding balance
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public List<Bill> getBillsWithOutstandingBalance() {
        return billingRepository.findBillsWithOutstandingBalance();
    }
    
    /**
     * Calculate total revenue for date range
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal revenue = billingRepository.calculateTotalRevenueByDateRange(startDate, endDate);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }
    
    /**
     * Calculate total collected amount for date range
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalCollected(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal collected = billingRepository.calculateTotalCollectedByDateRange(startDate, endDate);
        return collected != null ? collected : BigDecimal.ZERO;
    }
    
    /**
     * Calculate total outstanding amount
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalOutstanding() {
        BigDecimal outstanding = billingRepository.calculateTotalOutstandingAmount();
        return outstanding != null ? outstanding : BigDecimal.ZERO;
    }
    
    /**
     * Get payment statistics for date range
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public List<Object[]> getPaymentStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        return billingRepository.getPaymentStatisticsByDateRange(startDate, endDate);
    }
    
    /**
     * Get daily revenue summary
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public List<Object[]> getDailyRevenueSummary(LocalDateTime startDate, LocalDateTime endDate) {
        return billingRepository.getDailyRevenueSummary(startDate, endDate);
    }
    
    /**
     * Get service-wise revenue breakdown
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public Object[] getServiceWiseRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        return billingRepository.getServiceWiseRevenueSummary(startDate, endDate);
    }
    
    /**
     * Get payment method summary
     * Requirements: 4.3, 4.5
     */
    @Transactional(readOnly = true)
    public List<Object[]> getPaymentMethodSummary(LocalDateTime startDate, LocalDateTime endDate) {
        return billingRepository.getPaymentMethodSummary(startDate, endDate);
    }
    
    /**
     * Find bill by ID
     * Requirements: 4.1
     */
    @Transactional(readOnly = true)
    public Optional<Bill> findBillById(Long billId) {
        return billingRepository.findById(billId);
    }
    
    /**
     * Find bill by appointment
     * Requirements: 4.4
     */
    @Transactional(readOnly = true)
    public Optional<Bill> findBillByAppointment(Long appointmentId) {
        return billingRepository.findByAppointmentId(appointmentId);
    }
    
    /**
     * Get bills for date range
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public List<Bill> getBillsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return billingRepository.findBillsByDateRange(startDate, endDate);
    }
    
    /**
     * Get recent bills
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public Page<Bill> getRecentBills(Pageable pageable) {
        return billingRepository.findRecentBills(pageable);
    }
    
    /**
     * Get bills requiring attention (overdue or high amounts)
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public List<Bill> getBillsRequiringAttention(BigDecimal highAmountThreshold) {
        return billingRepository.findBillsRequiringAttention(highAmountThreshold);
    }
    
    /**
     * Get comprehensive financial summary
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public Object[] getFinancialSummary(LocalDateTime startDate, LocalDateTime endDate) {
        return billingRepository.getComprehensiveFinancialSummary(startDate, endDate);
    }
    
    /**
     * Get transactions by payment method and date range
     * Requirements: 4.3, 4.5
     */
    @Transactional(readOnly = true)
    public List<Bill> getTransactionsByPaymentMethod(String paymentMethod, 
                                                   LocalDateTime startDate, 
                                                   LocalDateTime endDate) {
        return billingRepository.findTransactionsByPaymentMethodAndDateRange(
            paymentMethod, startDate, endDate);
    }
    
    /**
     * Calculate average bill amount for date range
     * Requirements: 4.5
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateAverageBillAmount(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal average = billingRepository.calculateAverageBillAmount(startDate, endDate);
        return average != null ? average : BigDecimal.ZERO;
    }
    
    /**
     * Validate payment amount
     */
    private void validateAmount(BigDecimal amount, String fieldName) {
        if (amount == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
        
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        
        // Check for reasonable maximum amount (e.g., 1 million)
        BigDecimal maxAmount = new BigDecimal("1000000.00");
        if (amount.compareTo(maxAmount) > 0) {
            throw new IllegalArgumentException(fieldName + " exceeds maximum allowed amount");
        }
    }
    
    /**
     * Validate payment method
     */
    private void validatePaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required");
        }
        
        // Define allowed payment methods
        List<String> allowedMethods = List.of("CASH", "CARD", "UPI", "NET_BANKING", "CHEQUE", "INSURANCE");
        
        if (!allowedMethods.contains(paymentMethod.toUpperCase())) {
            throw new IllegalArgumentException("Invalid payment method: " + paymentMethod + 
                                             ". Allowed methods: " + allowedMethods);
        }
    }
}