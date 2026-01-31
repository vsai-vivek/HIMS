package com.hims.omega.frontoffice.repository;

import com.hims.omega.frontoffice.entity.Bill;
import com.hims.omega.frontoffice.entity.PaymentStatus;
import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillingRepository extends JpaRepository<Bill, Long> {
    
    // Basic queries by payment status
    List<Bill> findByPaymentStatus(PaymentStatus paymentStatus);
    
    Page<Bill> findByPaymentStatus(PaymentStatus paymentStatus, Pageable pageable);
    
    List<Bill> findByPaymentStatusIn(List<PaymentStatus> paymentStatuses);
    
    // Patient-specific billing queries
    List<Bill> findByPatient(Patient patient);
    
    List<Bill> findByPatientOrderByBillDateDesc(Patient patient);
    
    @Query("SELECT b FROM Bill b WHERE b.patient.patientId = :patientId ORDER BY b.billDate DESC")
    List<Bill> findByPatientId(@Param("patientId") Long patientId);
    
    @Query("SELECT b FROM Bill b WHERE b.patient.patientId = :patientId AND b.paymentStatus = :status")
    List<Bill> findByPatientIdAndPaymentStatus(
            @Param("patientId") Long patientId, 
            @Param("status") PaymentStatus status);
    
    // Appointment-specific billing
    Optional<Bill> findByAppointment(Appointment appointment);
    
    @Query("SELECT b FROM Bill b WHERE b.appointment.appointmentId = :appointmentId")
    Optional<Bill> findByAppointmentId(@Param("appointmentId") Long appointmentId);
    
    // Date range queries
    List<Bill> findByBillDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT b FROM Bill b WHERE b.billDate BETWEEN :startDate AND :endDate ORDER BY b.billDate DESC")
    List<Bill> findBillsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate AND " +
           "b.paymentStatus = :status " +
           "ORDER BY b.billDate DESC")
    List<Bill> findByDateRangeAndPaymentStatus(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") PaymentStatus status);
    
    // Payment date queries
    List<Bill> findByPaymentDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.paymentDate BETWEEN :startDate AND :endDate " +
           "ORDER BY b.paymentDate DESC")
    List<Bill> findByPaymentDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Due date and overdue queries
    List<Bill> findByDueDateBefore(LocalDateTime date);
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.dueDate < CURRENT_TIMESTAMP AND " +
           "b.paymentStatus IN ('PENDING', 'PARTIAL') " +
           "ORDER BY b.dueDate")
    List<Bill> findOverdueBills();
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.dueDate BETWEEN CURRENT_TIMESTAMP AND :futureDate AND " +
           "b.paymentStatus IN ('PENDING', 'PARTIAL') " +
           "ORDER BY b.dueDate")
    List<Bill> findBillsDueSoon(@Param("futureDate") LocalDateTime futureDate);
    
    // Amount-based queries
    @Query("SELECT b FROM Bill b WHERE b.totalAmount >= :minAmount AND b.totalAmount <= :maxAmount")
    List<Bill> findByTotalAmountBetween(
            @Param("minAmount") BigDecimal minAmount, 
            @Param("maxAmount") BigDecimal maxAmount);
    
    @Query("SELECT b FROM Bill b WHERE b.totalAmount > :amount ORDER BY b.totalAmount DESC")
    List<Bill> findByTotalAmountGreaterThan(@Param("amount") BigDecimal amount);
    
    // Outstanding balance queries
    @Query("SELECT b FROM Bill b WHERE " +
           "(b.totalAmount - b.paidAmount) > 0 AND " +
           "b.paymentStatus IN ('PENDING', 'PARTIAL') " +
           "ORDER BY b.billDate DESC")
    List<Bill> findBillsWithOutstandingBalance();
    
    @Query("SELECT b FROM Bill b WHERE " +
           "(b.totalAmount - b.paidAmount) >= :minBalance AND " +
           "b.paymentStatus IN ('PENDING', 'PARTIAL') " +
           "ORDER BY (b.totalAmount - b.paidAmount) DESC")
    List<Bill> findBillsWithOutstandingBalanceGreaterThan(@Param("minBalance") BigDecimal minBalance);
    
    // Revenue reporting queries
    @Query("SELECT SUM(b.totalAmount) FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalRevenueByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(b.paidAmount) FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalCollectedByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(b.paidAmount) FROM Bill b WHERE " +
           "b.paymentDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalCollectedByPaymentDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(b.totalAmount - b.paidAmount) FROM Bill b WHERE " +
           "b.paymentStatus IN ('PENDING', 'PARTIAL')")
    BigDecimal calculateTotalOutstandingAmount();
    
    // Payment statistics
    @Query("SELECT b.paymentStatus, COUNT(b), SUM(b.totalAmount), SUM(b.paidAmount) FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "GROUP BY b.paymentStatus")
    List<Object[]> getPaymentStatisticsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Daily revenue summaries
    @Query("SELECT DATE(b.billDate), COUNT(b), SUM(b.totalAmount), SUM(b.paidAmount) FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(b.billDate) " +
           "ORDER BY DATE(b.billDate)")
    List<Object[]> getDailyRevenueSummary(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT DATE(b.paymentDate), COUNT(b), SUM(b.paidAmount) FROM Bill b WHERE " +
           "b.paymentDate BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(b.paymentDate) " +
           "ORDER BY DATE(b.paymentDate)")
    List<Object[]> getDailyCollectionSummary(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Service-wise revenue breakdown
    @Query("SELECT " +
           "SUM(b.consultationFee), " +
           "SUM(b.procedureFee), " +
           "SUM(b.labTestFee), " +
           "COUNT(b) " +
           "FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate")
    Object[] getServiceWiseRevenueSummary(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Top patients by billing amount
    @Query("SELECT p.name, p.patientId, SUM(b.totalAmount), COUNT(b) FROM Bill b " +
           "JOIN b.patient p WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "GROUP BY p.patientId, p.name " +
           "ORDER BY SUM(b.totalAmount) DESC")
    List<Object[]> getTopPatientsByBillingAmount(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    // Billing history for patient
    @Query("SELECT b FROM Bill b WHERE " +
           "b.patient.patientId = :patientId " +
           "ORDER BY b.billDate DESC")
    Page<Bill> findBillingHistoryByPatient(
            @Param("patientId") Long patientId, 
            Pageable pageable);
    
    // Count queries for statistics
    @Query("SELECT COUNT(b) FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate")
    Long countBillsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(b) FROM Bill b WHERE " +
           "b.paymentStatus = :status AND " +
           "b.billDate BETWEEN :startDate AND :endDate")
    Long countBillsByStatusAndDateRange(
            @Param("status") PaymentStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Average billing amounts
    @Query("SELECT AVG(b.totalAmount) FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateAverageBillAmount(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Recent bills
    @Query("SELECT b FROM Bill b ORDER BY b.billDate DESC")
    Page<Bill> findRecentBills(Pageable pageable);
    
    // Bills requiring attention (overdue or high amounts)
    @Query("SELECT b FROM Bill b WHERE " +
           "(b.dueDate < CURRENT_TIMESTAMP AND b.paymentStatus IN ('PENDING', 'PARTIAL')) OR " +
           "(b.totalAmount > :highAmountThreshold AND b.paymentStatus = 'PENDING') " +
           "ORDER BY b.dueDate, b.totalAmount DESC")
    List<Bill> findBillsRequiringAttention(@Param("highAmountThreshold") BigDecimal highAmountThreshold);
    
    // Payment method queries for requirement 4.3
    @Query("SELECT b FROM Bill b WHERE b.paymentMethod = :paymentMethod ORDER BY b.billDate DESC")
    List<Bill> findByPaymentMethod(@Param("paymentMethod") String paymentMethod);
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.paymentMethod = :paymentMethod AND " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "ORDER BY b.billDate DESC")
    List<Bill> findByPaymentMethodAndDateRange(
            @Param("paymentMethod") String paymentMethod,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT b.paymentMethod, COUNT(b), SUM(b.paidAmount) FROM Bill b WHERE " +
           "b.paymentDate BETWEEN :startDate AND :endDate AND " +
           "b.paymentStatus IN ('PAID', 'PARTIAL') " +
           "GROUP BY b.paymentMethod " +
           "ORDER BY SUM(b.paidAmount) DESC")
    List<Object[]> getPaymentMethodSummary(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(b.paidAmount) FROM Bill b WHERE " +
           "b.paymentMethod = :paymentMethod AND " +
           "b.paymentDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalCollectedByPaymentMethod(
            @Param("paymentMethod") String paymentMethod,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Enhanced billing history queries for requirement 4.5
    @Query("SELECT b FROM Bill b WHERE " +
           "b.patient.patientId = :patientId AND " +
           "b.paymentStatus = :status " +
           "ORDER BY b.billDate DESC")
    List<Bill> findBillingHistoryByPatientAndStatus(
            @Param("patientId") Long patientId,
            @Param("status") PaymentStatus status);
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.patient.patientId = :patientId AND " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "ORDER BY b.billDate DESC")
    List<Bill> findBillingHistoryByPatientAndDateRange(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.patient.patientId = :patientId AND " +
           "b.paymentMethod = :paymentMethod " +
           "ORDER BY b.billDate DESC")
    List<Bill> findBillingHistoryByPatientAndPaymentMethod(
            @Param("patientId") Long patientId,
            @Param("paymentMethod") String paymentMethod);
    
    // Enhanced financial reporting for requirement 5.3
    @Query("SELECT " +
           "COUNT(b), " +
           "SUM(b.totalAmount), " +
           "SUM(b.paidAmount), " +
           "SUM(b.totalAmount - b.paidAmount), " +
           "AVG(b.totalAmount) " +
           "FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate")
    Object[] getComprehensiveFinancialSummary(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT " +
           "b.paymentStatus, " +
           "COUNT(b), " +
           "SUM(b.totalAmount), " +
           "SUM(b.paidAmount), " +
           "AVG(b.totalAmount) " +
           "FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "GROUP BY b.paymentStatus " +
           "ORDER BY b.paymentStatus")
    List<Object[]> getDetailedPaymentStatusBreakdown(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT " +
           "DATE(b.billDate), " +
           "b.paymentStatus, " +
           "COUNT(b), " +
           "SUM(b.totalAmount), " +
           "SUM(b.paidAmount) " +
           "FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(b.billDate), b.paymentStatus " +
           "ORDER BY DATE(b.billDate), b.paymentStatus")
    List<Object[]> getDailyPaymentStatusBreakdown(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT " +
           "MONTH(b.billDate), " +
           "YEAR(b.billDate), " +
           "COUNT(b), " +
           "SUM(b.totalAmount), " +
           "SUM(b.paidAmount), " +
           "SUM(b.totalAmount - b.paidAmount) " +
           "FROM Bill b WHERE " +
           "b.billDate BETWEEN :startDate AND :endDate " +
           "GROUP BY YEAR(b.billDate), MONTH(b.billDate) " +
           "ORDER BY YEAR(b.billDate), MONTH(b.billDate)")
    List<Object[]> getMonthlyRevenueSummary(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Transaction tracking queries for requirement 4.3
    @Query("SELECT b FROM Bill b WHERE " +
           "b.paymentDate BETWEEN :startDate AND :endDate AND " +
           "b.paymentStatus IN ('PAID', 'PARTIAL') " +
           "ORDER BY b.paymentDate DESC")
    List<Bill> findTransactionsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT b FROM Bill b WHERE " +
           "b.paymentDate BETWEEN :startDate AND :endDate AND " +
           "b.paymentMethod = :paymentMethod AND " +
           "b.paymentStatus IN ('PAID', 'PARTIAL') " +
           "ORDER BY b.paymentDate DESC")
    List<Bill> findTransactionsByPaymentMethodAndDateRange(
            @Param("paymentMethod") String paymentMethod,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Payment tracking for audit purposes
    @Query("SELECT COUNT(b) FROM Bill b WHERE " +
           "b.paymentDate BETWEEN :startDate AND :endDate AND " +
           "b.paymentMethod = :paymentMethod")
    Long countTransactionsByPaymentMethod(
            @Param("paymentMethod") String paymentMethod,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}