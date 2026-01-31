package com.hims.omega.frontoffice.controller;

import com.hims.omega.frontoffice.dto.DoctorRequestDTO;
import com.hims.omega.frontoffice.dto.DoctorResponseDTO;
import com.hims.omega.frontoffice.dto.DoctorUpdateDTO;
import com.hims.omega.frontoffice.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "*")
@Tag(name = "Doctors", description = "Doctor management, availability, and specialization operations")
public class DoctorController {
    
    @Autowired
    private DoctorService doctorService;
    
    // Create a new doctor
    @PostMapping
    @Operation(
        summary = "Create a new doctor",
        description = "Register a new doctor in the system with their specialization and contact information"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Doctor created successfully",
                    content = @Content(schema = @Schema(implementation = DoctorResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input or doctor already exists"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<DoctorResponseDTO> createDoctor(
            @Valid @RequestBody 
            @Parameter(description = "Doctor registration details", required = true)
            DoctorRequestDTO doctorRequest,
            @RequestHeader(value = "Staff-ID", defaultValue = "system") 
            @Parameter(description = "Staff ID for audit logging", required = false)
            String staffId) {
        try {
            DoctorResponseDTO createdDoctor = doctorService.createDoctor(doctorRequest, staffId);
            return new ResponseEntity<>(createdDoctor, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Get all doctors
    @GetMapping
    @Operation(
        summary = "Get all doctors",
        description = "Retrieve a list of all doctors in the system"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved doctors list",
                    content = @Content(schema = @Schema(implementation = DoctorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<DoctorResponseDTO>> getAllDoctors() {
        try {
            List<DoctorResponseDTO> doctors = doctorService.getAllDoctors();
            return new ResponseEntity<>(doctors, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Get doctor by ID
    @GetMapping("/{doctorId}")
    @Operation(
        summary = "Get doctor by ID",
        description = "Retrieve a specific doctor by their unique identifier"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Doctor found",
                    content = @Content(schema = @Schema(implementation = DoctorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Doctor not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<DoctorResponseDTO> getDoctorById(
            @PathVariable 
            @Parameter(description = "Doctor ID", required = true, example = "1")
            Long doctorId) {
        try {
            Optional<DoctorResponseDTO> doctor = doctorService.getDoctorById(doctorId);
            return doctor.map(d -> new ResponseEntity<>(d, HttpStatus.OK))
                         .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Get available doctors
    @GetMapping("/available")
    public ResponseEntity<List<DoctorResponseDTO>> getAvailableDoctors() {
        try {
            List<DoctorResponseDTO> doctors = doctorService.getAvailableDoctors();
            return new ResponseEntity<>(doctors, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Get doctors by specialization
    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<List<DoctorResponseDTO>> getDoctorsBySpecialization(
            @PathVariable String specialization) {
        try {
            List<DoctorResponseDTO> doctors = doctorService.getDoctorsBySpecialization(specialization);
            return new ResponseEntity<>(doctors, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Get available doctors by specialization
    @GetMapping("/available/specialization/{specialization}")
    public ResponseEntity<List<DoctorResponseDTO>> getAvailableDoctorsBySpecialization(
            @PathVariable String specialization) {
        try {
            List<DoctorResponseDTO> doctors = doctorService.getAvailableDoctorsBySpecialization(specialization);
            return new ResponseEntity<>(doctors, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Search doctors
    @GetMapping("/search")
    @Operation(
        summary = "Search doctors",
        description = "Search doctors by name or specialization using a keyword"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                    content = @Content(schema = @Schema(implementation = DoctorResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid search keyword"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<DoctorResponseDTO>> searchDoctors(
            @RequestParam 
            @Parameter(description = "Search keyword for doctor name or specialization", 
                      required = true, example = "cardiology")
            String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
            List<DoctorResponseDTO> doctors = doctorService.searchDoctors(keyword);
            return new ResponseEntity<>(doctors, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Update doctor
    @PutMapping("/{doctorId}")
    public ResponseEntity<DoctorResponseDTO> updateDoctor(
            @PathVariable Long doctorId,
            @Valid @RequestBody DoctorUpdateDTO updateDTO,
            @RequestHeader(value = "Staff-ID", defaultValue = "system") String staffId) {
        try {
            DoctorResponseDTO updatedDoctor = doctorService.updateDoctor(doctorId, updateDTO, staffId);
            return new ResponseEntity<>(updatedDoctor, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Update doctor availability
    @PatchMapping("/{doctorId}/availability")
    public ResponseEntity<DoctorResponseDTO> updateDoctorAvailability(
            @PathVariable Long doctorId,
            @RequestBody Map<String, Boolean> availabilityRequest,
            @RequestHeader(value = "Staff-ID", defaultValue = "system") String staffId) {
        try {
            Boolean isAvailable = availabilityRequest.get("isAvailable");
            if (isAvailable == null) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
            
            DoctorResponseDTO updatedDoctor = doctorService.updateDoctorAvailability(
                doctorId, isAvailable, staffId);
            return new ResponseEntity<>(updatedDoctor, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Soft delete doctor (set availability to false)
    @DeleteMapping("/{doctorId}")
    public ResponseEntity<Map<String, String>> deleteDoctor(
            @PathVariable Long doctorId,
            @RequestHeader(value = "Staff-ID", defaultValue = "system") String staffId) {
        try {
            doctorService.deleteDoctor(doctorId, staffId);
            return new ResponseEntity<>(
                Map.of("message", "Doctor soft deleted successfully"), 
                HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(
                Map.of("error", "Doctor not found"), 
                HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(
                Map.of("error", "Internal server error"), 
                HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Hard delete doctor (permanent deletion)
    @DeleteMapping("/{doctorId}/permanent")
    public ResponseEntity<Map<String, String>> hardDeleteDoctor(
            @PathVariable Long doctorId,
            @RequestHeader(value = "Staff-ID", defaultValue = "system") String staffId) {
        try {
            doctorService.hardDeleteDoctor(doctorId, staffId);
            return new ResponseEntity<>(
                Map.of("message", "Doctor permanently deleted"), 
                HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(
                Map.of("error", "Doctor not found"), 
                HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(
                Map.of("error", "Internal server error"), 
                HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Check if doctor exists
    @GetMapping("/{doctorId}/exists")
    public ResponseEntity<Map<String, Boolean>> checkDoctorExists(@PathVariable Long doctorId) {
        try {
            boolean exists = doctorService.doctorExists(doctorId);
            return new ResponseEntity<>(Map.of("exists", exists), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Get doctor statistics
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getDoctorStatistics() {
        try {
            long totalDoctors = doctorService.getDoctorCount();
            long availableDoctors = doctorService.getAvailableDoctorCount();
            
            Map<String, Long> statistics = Map.of(
                "totalDoctors", totalDoctors,
                "availableDoctors", availableDoctors,
                "unavailableDoctors", totalDoctors - availableDoctors
            );
            
            return new ResponseEntity<>(statistics, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Health check endpoint
    @GetMapping("/health")
    @Operation(
        summary = "Health check",
        description = "Check the health status of the Doctor service"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Service is healthy",
                    content = @Content(schema = @Schema(implementation = Map.class)))
    })
    public ResponseEntity<Map<String, String>> healthCheck() {
        return new ResponseEntity<>(
            Map.of("status", "UP", "service", "DoctorService"), 
            HttpStatus.OK);
    }
}