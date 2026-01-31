package com.hims.omega.frontoffice.controller;

import com.hims.omega.frontoffice.dto.*;
import com.hims.omega.frontoffice.entity.Bill;
import com.hims.omega.frontoffice.entity.PaymentStatus;
import com.hims.omega.frontoffice.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST Controller for billing and payment operations
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
 */
@RestController
@RequestMapping("/api/billing")
@CrossOrigin(origins = "*")
public class BillingController {
    
    private final BillingService billingService;
    
    @Autowired
    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }
    
    /**
     * Generate a consultation bill
     * Requirements: 4.1, 4.4
     */
    @PostMapping("/consultation")
    public ResponseEntity<BillResponseDTO> generateConsultationBill(
            @RequestParam Long patientId,
            @RequestParam(required = false) Long appointmentId,
            @RequestParam BigDecimal consultationFee) {
        try {
            Bill bill = billingService.generateConsultationBill(patientId, appointmentId, consultationFee);
            BillResponseDTO responseDTO = new BillResponseDTO(bill);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Generate a comprehensive bill for multiple services
     * Requirements: 4.1, 4.2
     */
    @PostMapping("/comprehensive")
    public ResponseEntity<BillResponseDTO> generateComprehensiveBill(
            @Valid @RequestBody BillRequestDTO requestDTO) {
        try {
            Bill bill = billingService.generateComprehensiveBill(
                requestDTO.getPatientId(),
                requestDTO.getAppointmentId(),
                requestDTO.getConsultationFee(),
                requestDTO.getProcedureFee(),
                requestDTO.getLabTestFee()
            );
            
            if (requestDTO.getNotes() != null) {
                bill.setNotes(requestDTO.getNotes());
            }
            
            BillResponseDTO responseDTO = new BillResponseDTO(bill);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get bill by ID
     * Requirements: 4.1
     */
    @GetMapping("/{billId}")
    public ResponseEntity<BillResponseDTO> getBillById(@PathVariable Long billId) {
        try {
            Optional<Bill> billOpt = billingService.findBillById(billId);
            if (billOpt.isPresent()) {
                BillResponseDTO responseDTO = new BillResponseDTO(billOpt.get());
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get bill by appointment ID
     * Requirements: 4.4
     */
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<BillResponseDTO> getBillByAppointment(@PathVariable Long appointmentId) {
        try {
            Optional<Bill> billOpt = billingService.findBillByAppointment(appointmentId);
            if (billOpt.isPresent()) {
                BillResponseDTO responseDTO = new BillResponseDTO(billOpt.get());
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Process payment for a bill
     * Requirements: 4.3, 4.5
     */
    @PostMapping("/{billId}/payment")
    public ResponseEntity<BillResponseDTO> processPayment(
            @PathVariable Long billId,
            @Valid @RequestBody PaymentDTO paymentDTO) {
        try {
            Bill updatedBill = billingService.processPayment(
                billId,
                paymentDTO.getPaymentAmount(),
                paymentDTO.getPaymentMethod()
            );
            
            if (paymentDTO.getNotes() != null) {
                updatedBill.setNotes(paymentDTO.getNotes());
            }
            
            BillResponseDTO responseDTO = new BillResponseDTO(updatedBill);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Process full payment for a bill
     * Requirements: 4.3, 4.5
     */
    @PostMapping("/{billId}/payment/full")
    public ResponseEntity<BillResponseDTO> processFullPayment(
            @PathVariable Long billId,
            @RequestParam String paymentMethod) {
        try {
            Bill updatedBill = billingService.processFullPayment(billId, paymentMethod);
            BillResponseDTO responseDTO = new BillResponseDTO(updatedBill);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update bill charges
     * Requirements: 4.1, 4.2
     */
    @PutMapping("/{billId}/charges")
    public ResponseEntity<BillResponseDTO> updateBillCharges(
            @PathVariable Long billId,
            @RequestParam(required = false) BigDecimal additionalConsultationFee,
            @RequestParam(required = false) BigDecimal additionalProcedureFee,
            @RequestParam(required = false) BigDecimal additionalLabTestFee) {
        try {
            Bill updatedBill = billingService.updateBillCharges(
                billId,
                additionalConsultationFee,
                additionalProcedureFee,
                additionalLabTestFee
            );
            BillResponseDTO responseDTO = new BillResponseDTO(updatedBill);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Cancel a bill
     * Requirements: 4.3
     */
    @PutMapping("/{billId}/cancel")
    public ResponseEntity<BillResponseDTO> cancelBill(@PathVariable Long billId) {
        try {
            Bill cancelledBill = billingService.cancelBill(billId);
            BillResponseDTO responseDTO = new BillResponseDTO(cancelledBill);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Process refund for a bill
     * Requirements: 4.3
     */
    @PostMapping("/{billId}/refund")
    public ResponseEntity<BillResponseDTO> processRefund(
            @PathVariable Long billId,
            @RequestParam BigDecimal refundAmount) {
        try {
            Bill refundedBill = billingService.processRefund(billId, refundAmount);
            BillResponseDTO responseDTO = new BillResponseDTO(refundedBill);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get patient billing history
     * Requirements: 4.5
     */
    @GetMapping("/patient/{patientId}/history")
    public ResponseEntity<Page<BillResponseDTO>> getPatientBillingHistory(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "billDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Bill> bills = billingService.getPatientBillingHistory(patientId, pageable);
            Page<BillResponseDTO> responseDTOs = bills.map(BillResponseDTO::new);
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get bills by payment status
     * Requirements: 4.3, 4.5
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<BillResponseDTO>> getBillsByPaymentStatus(
            @PathVariable PaymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "billDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Bill> bills = billingService.getBillsByPaymentStatus(status, pageable);
            Page<BillResponseDTO> responseDTOs = bills.map(BillResponseDTO::new);
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get overdue bills
     * Requirements: 4.5
     */
    @GetMapping("/overdue")
    public ResponseEntity<List<BillResponseDTO>> getOverdueBills() {
        try {
            List<Bill> bills = billingService.getOverdueBills();
            List<BillResponseDTO> responseDTOs = bills.stream()
                .map(BillResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get bills with outstanding balance
     * Requirements: 4.5
     */
    @GetMapping("/outstanding")
    public ResponseEntity<List<BillResponseDTO>> getBillsWithOutstandingBalance() {
        try {
            List<Bill> bills = billingService.getBillsWithOutstandingBalance();
            List<BillResponseDTO> responseDTOs = bills.stream()
                .map(BillResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get recent bills
     * Requirements: 4.5
     */
    @GetMapping("/recent")
    public ResponseEntity<Page<BillResponseDTO>> getRecentBills(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Bill> bills = billingService.getRecentBills(pageable);
            Page<BillResponseDTO> responseDTOs = bills.map(BillResponseDTO::new);
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get bills by date range
     * Requirements: 4.5
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<BillResponseDTO>> getBillsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<Bill> bills = billingService.getBillsByDateRange(startDate, endDate);
            List<BillResponseDTO> responseDTOs = bills.stream()
                .map(BillResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get comprehensive billing summary
     * Requirements: 4.5
     */
    @GetMapping("/summary")
    public ResponseEntity<BillingSummaryDTO> getBillingSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            BillingSummaryDTO summary = new BillingSummaryDTO(startDate, endDate);
            
            // Calculate financial metrics
            summary.setTotalRevenue(billingService.calculateTotalRevenue(startDate, endDate));
            summary.setTotalCollected(billingService.calculateTotalCollected(startDate, endDate));
            summary.setTotalOutstanding(billingService.calculateTotalOutstanding());
            summary.setAverageBillAmount(billingService.calculateAverageBillAmount(startDate, endDate));
            
            // Get payment method breakdown
            List<Object[]> paymentMethodStats = billingService.getPaymentMethodSummary(startDate, endDate);
            Map<String, BigDecimal> paymentMethodBreakdown = new HashMap<>();
            for (Object[] stat : paymentMethodStats) {
                paymentMethodBreakdown.put((String) stat[0], (BigDecimal) stat[1]);
            }
            summary.setPaymentMethodBreakdown(paymentMethodBreakdown);
            
            // Get service-wise revenue
            Object[] serviceRevenue = billingService.getServiceWiseRevenue(startDate, endDate);
            Map<String, BigDecimal> serviceWiseRevenue = new HashMap<>();
            if (serviceRevenue != null && serviceRevenue.length >= 3) {
                serviceWiseRevenue.put("Consultation", (BigDecimal) serviceRevenue[0]);
                serviceWiseRevenue.put("Procedure", (BigDecimal) serviceRevenue[1]);
                serviceWiseRevenue.put("Lab Test", (BigDecimal) serviceRevenue[2]);
            }
            summary.setServiceWiseRevenue(serviceWiseRevenue);
            
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get revenue statistics
     * Requirements: 4.5
     */
    @GetMapping("/revenue/total")
    public ResponseEntity<BigDecimal> getTotalRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            BigDecimal totalRevenue = billingService.calculateTotalRevenue(startDate, endDate);
            return new ResponseEntity<>(totalRevenue, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(BigDecimal.ZERO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get collected amount statistics
     * Requirements: 4.5
     */
    @GetMapping("/collected/total")
    public ResponseEntity<BigDecimal> getTotalCollected(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            BigDecimal totalCollected = billingService.calculateTotalCollected(startDate, endDate);
            return new ResponseEntity<>(totalCollected, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(BigDecimal.ZERO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get outstanding amount statistics
     * Requirements: 4.5
     */
    @GetMapping("/outstanding/total")
    public ResponseEntity<BigDecimal> getTotalOutstanding() {
        try {
            BigDecimal totalOutstanding = billingService.calculateTotalOutstanding();
            return new ResponseEntity<>(totalOutstanding, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(BigDecimal.ZERO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get payment method summary
     * Requirements: 4.3, 4.5
     */
    @GetMapping("/payment-methods/summary")
    public ResponseEntity<Map<String, BigDecimal>> getPaymentMethodSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<Object[]> paymentMethodStats = billingService.getPaymentMethodSummary(startDate, endDate);
            Map<String, BigDecimal> summary = new HashMap<>();
            for (Object[] stat : paymentMethodStats) {
                summary.put((String) stat[0], (BigDecimal) stat[1]);
            }
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}