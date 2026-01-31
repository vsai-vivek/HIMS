package com.hims.omega.frontoffice.controller;

import com.hims.omega.frontoffice.dto.*;
import com.hims.omega.frontoffice.entity.Appointment;
import com.hims.omega.frontoffice.entity.AppointmentStatus;
import com.hims.omega.frontoffice.entity.Doctor;
import com.hims.omega.frontoffice.service.AppointmentService;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST Controller for appointment management operations
 * Requirements: 2.1, 2.2, 2.3, 2.4, 2.5
 */
@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {
    
    private final AppointmentService appointmentService;
    
    @Autowired
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }
    
    /**
     * Create a new appointment
     * Requirements: 2.1, 2.4
     */
    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> createAppointment(
            @Valid @RequestBody AppointmentRequestDTO requestDTO) {
        try {
            Appointment appointment = appointmentService.createAppointment(
                requestDTO.getPatientId(),
                requestDTO.getDoctorId(),
                requestDTO.getAppointmentDateTime(),
                requestDTO.getConsultationRoom()
            );
            AppointmentResponseDTO responseDTO = new AppointmentResponseDTO(appointment);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get appointment by ID
     * Requirements: 2.1
     */
    @GetMapping("/{appointmentId}")
    public ResponseEntity<AppointmentResponseDTO> getAppointmentById(@PathVariable Long appointmentId) {
        try {
            Optional<Appointment> appointmentOpt = appointmentService.findAppointmentById(appointmentId);
            if (appointmentOpt.isPresent()) {
                AppointmentResponseDTO responseDTO = new AppointmentResponseDTO(appointmentOpt.get());
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update an existing appointment
     * Requirements: 2.2, 2.4
     */
    @PutMapping("/{appointmentId}")
    public ResponseEntity<AppointmentResponseDTO> updateAppointment(
            @PathVariable Long appointmentId,
            @Valid @RequestBody AppointmentUpdateDTO updateDTO) {
        try {
            Appointment updatedAppointment = appointmentService.updateAppointment(
                appointmentId,
                updateDTO.getAppointmentDateTime(),
                updateDTO.getConsultationRoom()
            );
            AppointmentResponseDTO responseDTO = new AppointmentResponseDTO(updatedAppointment);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Cancel an appointment
     * Requirements: 2.2
     */
    @PutMapping("/{appointmentId}/cancel")
    public ResponseEntity<AppointmentResponseDTO> cancelAppointment(@PathVariable Long appointmentId) {
        try {
            Appointment cancelledAppointment = appointmentService.cancelAppointment(appointmentId);
            AppointmentResponseDTO responseDTO = new AppointmentResponseDTO(cancelledAppointment);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Start consultation for an appointment
     * Requirements: 2.5
     */
    @PutMapping("/{appointmentId}/start")
    public ResponseEntity<AppointmentResponseDTO> startConsultation(@PathVariable Long appointmentId) {
        try {
            Appointment appointment = appointmentService.startConsultation(appointmentId);
            AppointmentResponseDTO responseDTO = new AppointmentResponseDTO(appointment);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Complete an appointment
     * Requirements: 2.5
     */
    @PutMapping("/{appointmentId}/complete")
    public ResponseEntity<AppointmentResponseDTO> completeAppointment(@PathVariable Long appointmentId) {
        try {
            Appointment appointment = appointmentService.completeAppointment(appointmentId);
            AppointmentResponseDTO responseDTO = new AppointmentResponseDTO(appointment);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Check doctor availability for a specific time slot
     * Requirements: 2.1, 2.3
     */
    @GetMapping("/availability/doctor/{doctorId}")
    public ResponseEntity<Boolean> checkDoctorAvailability(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime appointmentDateTime) {
        try {
            boolean isAvailable = appointmentService.isDoctorAvailable(doctorId, appointmentDateTime);
            return new ResponseEntity<>(isAvailable, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get doctor's daily schedule
     * Requirements: 2.3
     */
    @GetMapping("/schedule/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getDoctorDailySchedule(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        try {
            List<Appointment> appointments = appointmentService.getDoctorDailySchedule(doctorId, date);
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Suggest alternative appointment slots when conflicts occur
     * Requirements: 2.4
     */
    @GetMapping("/alternatives/doctor/{doctorId}")
    public ResponseEntity<List<LocalDateTime>> suggestAlternativeSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime preferredTime) {
        try {
            List<LocalDateTime> alternatives = appointmentService.suggestAlternativeSlots(doctorId, preferredTime);
            return new ResponseEntity<>(alternatives, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Find available doctors for a specific time slot
     * Requirements: 2.4
     */
    @GetMapping("/available-doctors")
    public ResponseEntity<List<DoctorAvailabilityDTO>> findAvailableDoctors(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime appointmentDateTime) {
        try {
            List<Doctor> availableDoctors = appointmentService.findAvailableDoctors(appointmentDateTime);
            List<DoctorAvailabilityDTO> responseDTOs = availableDoctors.stream()
                .map(DoctorAvailabilityDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get appointments by patient
     * Requirements: 2.1
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByPatient(@PathVariable Long patientId) {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patientId);
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get appointments by doctor
     * Requirements: 2.1
     */
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsByDoctor(doctorId);
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get appointments by status with pagination
     * Requirements: 2.5
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<AppointmentResponseDTO>> getAppointmentsByStatus(
            @PathVariable AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "appointmentDateTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Appointment> appointments = appointmentService.getAppointmentsByStatus(status, pageable);
            Page<AppointmentResponseDTO> responseDTOs = appointments.map(AppointmentResponseDTO::new);
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get today's appointments
     * Requirements: 2.1
     */
    @GetMapping("/today")
    public ResponseEntity<List<AppointmentResponseDTO>> getTodaysAppointments() {
        try {
            List<Appointment> appointments = appointmentService.getTodaysAppointments();
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get today's appointments for a specific doctor
     * Requirements: 2.1, 2.3
     */
    @GetMapping("/today/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getTodaysAppointmentsByDoctor(@PathVariable Long doctorId) {
        try {
            List<Appointment> appointments = appointmentService.getTodaysAppointmentsByDoctor(doctorId);
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get upcoming appointments
     * Requirements: 2.1
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<AppointmentResponseDTO>> getUpcomingAppointments() {
        try {
            List<Appointment> appointments = appointmentService.getUpcomingAppointments();
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get upcoming appointments for a patient
     * Requirements: 2.1
     */
    @GetMapping("/upcoming/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getUpcomingAppointmentsByPatient(@PathVariable Long patientId) {
        try {
            List<Appointment> appointments = appointmentService.getUpcomingAppointmentsByPatient(patientId);
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get appointments in a date range
     * Requirements: 2.1
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsByDateRange(startDate, endDate);
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get overdue appointments
     * Requirements: 2.5
     */
    @GetMapping("/overdue")
    public ResponseEntity<List<AppointmentResponseDTO>> getOverdueAppointments() {
        try {
            List<Appointment> appointments = appointmentService.getOverdueAppointments();
            List<AppointmentResponseDTO> responseDTOs = appointments.stream()
                .map(AppointmentResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}