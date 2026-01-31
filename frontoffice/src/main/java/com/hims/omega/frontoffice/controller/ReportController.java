package com.hims.omega.frontoffice.controller;

import com.hims.omega.frontoffice.dto.*;
import com.hims.omega.frontoffice.entity.*;
import com.hims.omega.frontoffice.service.AppointmentService;
import com.hims.omega.frontoffice.service.BillingService;
import com.hims.omega.frontoffice.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST Controller for reporting and analytics operations
 * Requirements: 5.1, 5.2, 5.3, 5.5
 */
@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {
    
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final BillingService billingService;
    
    @Autowired
    public ReportController(PatientService patientService,
                          AppointmentService appointmentService,
                          BillingService billingService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.billingService = billingService;
    }
    
    /**
     * Generate daily registration report
     * Requirements: 5.1
     */
    @GetMapping("/registration/daily")
    public ResponseEntity<DailyRegistrationReportDTO> getDailyRegistrationReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            DailyRegistrationReportDTO report = new DailyRegistrationReportDTO(startDate, endDate);
            
            // Get all patients in date range
            Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);
            Page<Patient> allPatients = patientService.searchPatients(
                null, null, null, null, null, null, null, pageable);
            
            // Filter patients by registration date
            List<Patient> patientsInRange = allPatients.getContent().stream()
                .filter(p -> p.getRegistrationDate().isAfter(startDate) && 
                           p.getRegistrationDate().isBefore(endDate))
                .collect(Collectors.toList());
            
            // Calculate basic statistics
            report.setTotalRegistrations(patientsInRange.size());
            
            // Registration type breakdown
            Map<RegistrationType, Integer> typeBreakdown = new HashMap<>();
            int walkInCount = 0;
            int onlineCount = 0;
            
            for (Patient patient : patientsInRange) {
                RegistrationType type = patient.getRegistrationType();
                typeBreakdown.put(type, typeBreakdown.getOrDefault(type, 0) + 1);
                
                if (type == RegistrationType.WALK_IN) {
                    walkInCount++;
                } else if (type == RegistrationType.ONLINE) {
                    onlineCount++;
                }
            }
            
            report.setWalkInRegistrations(walkInCount);
            report.setOnlineRegistrations(onlineCount);
            report.setRegistrationTypeBreakdown(typeBreakdown);
            
            // Gender breakdown
            Map<String, Integer> genderBreakdown = new HashMap<>();
            for (Patient patient : patientsInRange) {
                String gender = patient.getGender().toString();
                genderBreakdown.put(gender, genderBreakdown.getOrDefault(gender, 0) + 1);
            }
            report.setGenderBreakdown(genderBreakdown);
            
            // Age group breakdown
            Map<String, Integer> ageGroupBreakdown = new HashMap<>();
            double totalAge = 0;
            for (Patient patient : patientsInRange) {
                int age = patient.getAge();
                totalAge += age;
                
                String ageGroup;
                if (age < 18) {
                    ageGroup = "Under 18";
                } else if (age < 30) {
                    ageGroup = "18-29";
                } else if (age < 50) {
                    ageGroup = "30-49";
                } else if (age < 65) {
                    ageGroup = "50-64";
                } else {
                    ageGroup = "65+";
                }
                
                ageGroupBreakdown.put(ageGroup, ageGroupBreakdown.getOrDefault(ageGroup, 0) + 1);
            }
            
            report.setAgeGroupBreakdown(ageGroupBreakdown);
            report.setAverageAge(patientsInRange.isEmpty() ? 0.0 : totalAge / patientsInRange.size());
            
            return new ResponseEntity<>(report, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Generate appointment statistics report
     * Requirements: 5.2
     */
    @GetMapping("/appointments/statistics")
    public ResponseEntity<AppointmentStatisticsDTO> getAppointmentStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            AppointmentStatisticsDTO statistics = new AppointmentStatisticsDTO(startDate, endDate);
            
            // Get all appointments in date range
            List<Appointment> appointments = appointmentService.getAppointmentsByDateRange(startDate, endDate);
            
            // Calculate basic statistics
            statistics.setTotalAppointments(appointments.size());
            
            // Status breakdown
            Map<AppointmentStatus, Integer> statusBreakdown = new HashMap<>();
            int scheduled = 0, completed = 0, cancelled = 0, noShow = 0;
            
            for (Appointment appointment : appointments) {
                AppointmentStatus status = appointment.getStatus();
                statusBreakdown.put(status, statusBreakdown.getOrDefault(status, 0) + 1);
                
                switch (status) {
                    case SCHEDULED -> scheduled++;
                    case COMPLETED -> completed++;
                    case CANCELLED -> cancelled++;
                    // Note: NO_SHOW status would need to be added to AppointmentStatus enum
                }
            }
            
            statistics.setScheduledAppointments(scheduled);
            statistics.setCompletedAppointments(completed);
            statistics.setCancelledAppointments(cancelled);
            statistics.setNoShowAppointments(noShow);
            statistics.setStatusBreakdown(statusBreakdown);
            
            // Calculate rates
            if (appointments.size() > 0) {
                statistics.setCompletionRate((double) completed / appointments.size() * 100);
                statistics.setCancellationRate((double) cancelled / appointments.size() * 100);
                statistics.setNoShowRate((double) noShow / appointments.size() * 100);
            }
            
            // Doctor appointment counts
            Map<String, Integer> doctorCounts = new HashMap<>();
            for (Appointment appointment : appointments) {
                String doctorName = appointment.getDoctor().getName();
                doctorCounts.put(doctorName, doctorCounts.getOrDefault(doctorName, 0) + 1);
            }
            statistics.setDoctorAppointmentCounts(doctorCounts);
            
            // Hourly distribution
            Map<String, Integer> hourlyDistribution = new HashMap<>();
            for (Appointment appointment : appointments) {
                int hour = appointment.getAppointmentDateTime().getHour();
                String hourRange = hour + ":00-" + (hour + 1) + ":00";
                hourlyDistribution.put(hourRange, hourlyDistribution.getOrDefault(hourRange, 0) + 1);
            }
            statistics.setHourlyDistribution(hourlyDistribution);
            
            // Average appointments per day
            long daysBetween = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
            if (daysBetween > 0) {
                statistics.setAverageAppointmentsPerDay((int) (appointments.size() / daysBetween));
            }
            
            return new ResponseEntity<>(statistics, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Generate financial report
     * Requirements: 5.3
     */
    @GetMapping("/financial/summary")
    public ResponseEntity<BillingSummaryDTO> getFinancialReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            BillingSummaryDTO summary = new BillingSummaryDTO(startDate, endDate);
            
            // Get bills in date range
            List<Bill> bills = billingService.getBillsByDateRange(startDate, endDate);
            
            // Calculate financial metrics
            summary.setTotalRevenue(billingService.calculateTotalRevenue(startDate, endDate));
            summary.setTotalCollected(billingService.calculateTotalCollected(startDate, endDate));
            summary.setTotalOutstanding(billingService.calculateTotalOutstanding());
            summary.setAverageBillAmount(billingService.calculateAverageBillAmount(startDate, endDate));
            
            // Bill counts by status
            summary.setTotalBillsGenerated(bills.size());
            summary.setPaidBillsCount((int) bills.stream().filter(Bill::isFullyPaid).count());
            summary.setPendingBillsCount((int) bills.stream()
                .filter(b -> b.getPaymentStatus() == PaymentStatus.PENDING).count());
            summary.setOverdueBillsCount((int) bills.stream().filter(Bill::isOverdue).count());
            
            // Payment method breakdown
            List<Object[]> paymentMethodStats = billingService.getPaymentMethodSummary(startDate, endDate);
            Map<String, BigDecimal> paymentMethodBreakdown = new HashMap<>();
            for (Object[] stat : paymentMethodStats) {
                paymentMethodBreakdown.put((String) stat[0], (BigDecimal) stat[1]);
            }
            summary.setPaymentMethodBreakdown(paymentMethodBreakdown);
            
            // Service-wise revenue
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
     * Export daily registration report
     * Requirements: 5.5
     */
    @GetMapping("/registration/export")
    public ResponseEntity<String> exportRegistrationReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "csv") String format) {
        try {
            // Get registration report data
            ResponseEntity<DailyRegistrationReportDTO> reportResponse = 
                getDailyRegistrationReport(startDate, endDate);
            
            if (reportResponse.getBody() == null) {
                return new ResponseEntity<>("Failed to generate report", HttpStatus.INTERNAL_SERVER_ERROR);
            }
            
            DailyRegistrationReportDTO report = reportResponse.getBody();
            
            // Generate CSV format (simplified)
            StringBuilder csv = new StringBuilder();
            csv.append("Registration Report\n");
            csv.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n\n");
            csv.append("Total Registrations,").append(report.getTotalRegistrations()).append("\n");
            csv.append("Walk-in Registrations,").append(report.getWalkInRegistrations()).append("\n");
            csv.append("Online Registrations,").append(report.getOnlineRegistrations()).append("\n");
            csv.append("Average Age,").append(report.getAverageAge()).append("\n\n");
            
            csv.append("Gender Breakdown\n");
            if (report.getGenderBreakdown() != null) {
                for (Map.Entry<String, Integer> entry : report.getGenderBreakdown().entrySet()) {
                    csv.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
                }
            }
            
            return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=registration_report.csv")
                .body(csv.toString());
        } catch (Exception e) {
            return new ResponseEntity<>("Export failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Export appointment statistics report
     * Requirements: 5.5
     */
    @GetMapping("/appointments/export")
    public ResponseEntity<String> exportAppointmentStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "csv") String format) {
        try {
            // Get appointment statistics data
            ResponseEntity<AppointmentStatisticsDTO> statsResponse = 
                getAppointmentStatistics(startDate, endDate);
            
            if (statsResponse.getBody() == null) {
                return new ResponseEntity<>("Failed to generate statistics", HttpStatus.INTERNAL_SERVER_ERROR);
            }
            
            AppointmentStatisticsDTO stats = statsResponse.getBody();
            
            // Generate CSV format (simplified)
            StringBuilder csv = new StringBuilder();
            csv.append("Appointment Statistics Report\n");
            csv.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n\n");
            csv.append("Total Appointments,").append(stats.getTotalAppointments()).append("\n");
            csv.append("Completed Appointments,").append(stats.getCompletedAppointments()).append("\n");
            csv.append("Cancelled Appointments,").append(stats.getCancelledAppointments()).append("\n");
            csv.append("Completion Rate,").append(stats.getCompletionRate()).append("%\n");
            csv.append("Cancellation Rate,").append(stats.getCancellationRate()).append("%\n\n");
            
            csv.append("Doctor Appointment Counts\n");
            if (stats.getDoctorAppointmentCounts() != null) {
                for (Map.Entry<String, Integer> entry : stats.getDoctorAppointmentCounts().entrySet()) {
                    csv.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
                }
            }
            
            return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=appointment_statistics.csv")
                .body(csv.toString());
        } catch (Exception e) {
            return new ResponseEntity<>("Export failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Export financial report
     * Requirements: 5.5
     */
    @GetMapping("/financial/export")
    public ResponseEntity<String> exportFinancialReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "csv") String format) {
        try {
            // Get financial report data
            ResponseEntity<BillingSummaryDTO> reportResponse = 
                getFinancialReport(startDate, endDate);
            
            if (reportResponse.getBody() == null) {
                return new ResponseEntity<>("Failed to generate financial report", HttpStatus.INTERNAL_SERVER_ERROR);
            }
            
            BillingSummaryDTO report = reportResponse.getBody();
            
            // Generate CSV format (simplified)
            StringBuilder csv = new StringBuilder();
            csv.append("Financial Report\n");
            csv.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n\n");
            csv.append("Total Revenue,").append(report.getTotalRevenue()).append("\n");
            csv.append("Total Collected,").append(report.getTotalCollected()).append("\n");
            csv.append("Total Outstanding,").append(report.getTotalOutstanding()).append("\n");
            csv.append("Average Bill Amount,").append(report.getAverageBillAmount()).append("\n");
            csv.append("Total Bills Generated,").append(report.getTotalBillsGenerated()).append("\n");
            csv.append("Paid Bills Count,").append(report.getPaidBillsCount()).append("\n");
            csv.append("Pending Bills Count,").append(report.getPendingBillsCount()).append("\n\n");
            
            csv.append("Payment Method Breakdown\n");
            if (report.getPaymentMethodBreakdown() != null) {
                for (Map.Entry<String, BigDecimal> entry : report.getPaymentMethodBreakdown().entrySet()) {
                    csv.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
                }
            }
            
            return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=financial_report.csv")
                .body(csv.toString());
        } catch (Exception e) {
            return new ResponseEntity<>("Export failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get comprehensive dashboard data
     * Requirements: 5.1, 5.2, 5.3
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            Map<String, Object> dashboard = new HashMap<>();
            
            // Get registration data
            ResponseEntity<DailyRegistrationReportDTO> registrationResponse = 
                getDailyRegistrationReport(startDate, endDate);
            if (registrationResponse.getBody() != null) {
                dashboard.put("registrationReport", registrationResponse.getBody());
            }
            
            // Get appointment statistics
            ResponseEntity<AppointmentStatisticsDTO> appointmentResponse = 
                getAppointmentStatistics(startDate, endDate);
            if (appointmentResponse.getBody() != null) {
                dashboard.put("appointmentStatistics", appointmentResponse.getBody());
            }
            
            // Get financial data
            ResponseEntity<BillingSummaryDTO> financialResponse = 
                getFinancialReport(startDate, endDate);
            if (financialResponse.getBody() != null) {
                dashboard.put("financialSummary", financialResponse.getBody());
            }
            
            return new ResponseEntity<>(dashboard, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}