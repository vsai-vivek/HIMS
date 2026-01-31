package com.hims.omega.frontoffice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for billing summary and analytics
 * Requirements: 4.5
 */
public class BillingSummaryDTO {
    
    private LocalDateTime reportDate;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalRevenue;
    private BigDecimal totalCollected;
    private BigDecimal totalOutstanding;
    private BigDecimal averageBillAmount;
    private Integer totalBillsGenerated;
    private Integer paidBillsCount;
    private Integer pendingBillsCount;
    private Integer overdueBillsCount;
    private Map<String, BigDecimal> paymentMethodBreakdown;
    private Map<String, BigDecimal> serviceWiseRevenue;
    private List<DailyRevenueDTO> dailyRevenue;
    
    // Constructors
    public BillingSummaryDTO() {
        this.reportDate = LocalDateTime.now();
    }
    
    public BillingSummaryDTO(LocalDateTime startDate, LocalDateTime endDate) {
        this();
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Getters and Setters
    public LocalDateTime getReportDate() {
        return reportDate;
    }
    
    public void setReportDate(LocalDateTime reportDate) {
        this.reportDate = reportDate;
    }
    
    public LocalDateTime getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }
    
    public LocalDateTime getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public BigDecimal getTotalCollected() {
        return totalCollected;
    }
    
    public void setTotalCollected(BigDecimal totalCollected) {
        this.totalCollected = totalCollected;
    }
    
    public BigDecimal getTotalOutstanding() {
        return totalOutstanding;
    }
    
    public void setTotalOutstanding(BigDecimal totalOutstanding) {
        this.totalOutstanding = totalOutstanding;
    }
    
    public BigDecimal getAverageBillAmount() {
        return averageBillAmount;
    }
    
    public void setAverageBillAmount(BigDecimal averageBillAmount) {
        this.averageBillAmount = averageBillAmount;
    }
    
    public Integer getTotalBillsGenerated() {
        return totalBillsGenerated;
    }
    
    public void setTotalBillsGenerated(Integer totalBillsGenerated) {
        this.totalBillsGenerated = totalBillsGenerated;
    }
    
    public Integer getPaidBillsCount() {
        return paidBillsCount;
    }
    
    public void setPaidBillsCount(Integer paidBillsCount) {
        this.paidBillsCount = paidBillsCount;
    }
    
    public Integer getPendingBillsCount() {
        return pendingBillsCount;
    }
    
    public void setPendingBillsCount(Integer pendingBillsCount) {
        this.pendingBillsCount = pendingBillsCount;
    }
    
    public Integer getOverdueBillsCount() {
        return overdueBillsCount;
    }
    
    public void setOverdueBillsCount(Integer overdueBillsCount) {
        this.overdueBillsCount = overdueBillsCount;
    }
    
    public Map<String, BigDecimal> getPaymentMethodBreakdown() {
        return paymentMethodBreakdown;
    }
    
    public void setPaymentMethodBreakdown(Map<String, BigDecimal> paymentMethodBreakdown) {
        this.paymentMethodBreakdown = paymentMethodBreakdown;
    }
    
    public Map<String, BigDecimal> getServiceWiseRevenue() {
        return serviceWiseRevenue;
    }
    
    public void setServiceWiseRevenue(Map<String, BigDecimal> serviceWiseRevenue) {
        this.serviceWiseRevenue = serviceWiseRevenue;
    }
    
    public List<DailyRevenueDTO> getDailyRevenue() {
        return dailyRevenue;
    }
    
    public void setDailyRevenue(List<DailyRevenueDTO> dailyRevenue) {
        this.dailyRevenue = dailyRevenue;
    }
    
    // Inner class for daily revenue data
    public static class DailyRevenueDTO {
        private LocalDateTime date;
        private BigDecimal revenue;
        private Integer billCount;
        
        public DailyRevenueDTO() {}
        
        public DailyRevenueDTO(LocalDateTime date, BigDecimal revenue, Integer billCount) {
            this.date = date;
            this.revenue = revenue;
            this.billCount = billCount;
        }
        
        // Getters and Setters
        public LocalDateTime getDate() {
            return date;
        }
        
        public void setDate(LocalDateTime date) {
            this.date = date;
        }
        
        public BigDecimal getRevenue() {
            return revenue;
        }
        
        public void setRevenue(BigDecimal revenue) {
            this.revenue = revenue;
        }
        
        public Integer getBillCount() {
            return billCount;
        }
        
        public void setBillCount(Integer billCount) {
            this.billCount = billCount;
        }
    }
}