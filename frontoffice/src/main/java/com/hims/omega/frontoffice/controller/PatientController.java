package com.hims.omega.frontoffice.controller;

import com.hims.omega.frontoffice.dto.PatientRegistrationDTO;
import com.hims.omega.frontoffice.dto.PatientResponseDTO;
import com.hims.omega.frontoffice.dto.PatientUpdateDTO;
import com.hims.omega.frontoffice.entity.Gender;
import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.entity.RegistrationType;
import com.hims.omega.frontoffice.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST Controller for patient management operations
 * Requirements: 1.1, 1.2, 1.3, 1.4, 1.5
 */
@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {
    
    private final PatientService patientService;
    
    @Autowired
    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }
    
    /**
     * Register a new patient
     * Requirements: 1.1, 1.2, 1.4, 1.5
     */
    @PostMapping("/register")
    public ResponseEntity<PatientResponseDTO> registerPatient(
            @Valid @RequestBody PatientRegistrationDTO registrationDTO) {
        try {
            Patient patient = convertToEntity(registrationDTO);
            Patient savedPatient = patientService.registerPatient(patient);
            PatientResponseDTO responseDTO = new PatientResponseDTO(savedPatient);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Register a walk-in patient (convenience endpoint)
     * Requirements: 1.4
     */
    @PostMapping("/register/walk-in")
    public ResponseEntity<PatientResponseDTO> registerWalkInPatient(
            @Valid @RequestBody PatientRegistrationDTO registrationDTO) {
        try {
            Patient patient = patientService.registerWalkInPatient(
                registrationDTO.getName(),
                registrationDTO.getAge(),
                registrationDTO.getGender(),
                registrationDTO.getContactInfo(),
                registrationDTO.getAddress(),
                registrationDTO.getMedicalHistory()
            );
            PatientResponseDTO responseDTO = new PatientResponseDTO(patient);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Register an online patient (convenience endpoint)
     * Requirements: 1.5
     */
    @PostMapping("/register/online")
    public ResponseEntity<PatientResponseDTO> registerOnlinePatient(
            @Valid @RequestBody PatientRegistrationDTO registrationDTO) {
        try {
            Patient patient = patientService.registerOnlinePatient(
                registrationDTO.getName(),
                registrationDTO.getAge(),
                registrationDTO.getGender(),
                registrationDTO.getContactInfo(),
                registrationDTO.getAddress(),
                registrationDTO.getMedicalHistory()
            );
            PatientResponseDTO responseDTO = new PatientResponseDTO(patient);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get patient by ID
     * Requirements: 1.1
     */
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientResponseDTO> getPatientById(@PathVariable Long patientId) {
        try {
            Optional<Patient> patientOpt = patientService.findPatientById(patientId);
            if (patientOpt.isPresent()) {
                PatientResponseDTO responseDTO = new PatientResponseDTO(patientOpt.get());
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get patient by contact information
     * Requirements: 1.1
     */
    @GetMapping("/contact/{contactInfo}")
    public ResponseEntity<PatientResponseDTO> getPatientByContactInfo(@PathVariable String contactInfo) {
        try {
            Optional<Patient> patientOpt = patientService.findPatientByContactInfo(contactInfo);
            if (patientOpt.isPresent()) {
                PatientResponseDTO responseDTO = new PatientResponseDTO(patientOpt.get());
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update patient information
     * Requirements: 1.2, 1.3
     */
    @PutMapping("/{patientId}")
    public ResponseEntity<PatientResponseDTO> updatePatient(
            @PathVariable Long patientId,
            @Valid @RequestBody PatientUpdateDTO updateDTO) {
        try {
            Patient updatedPatient = convertToEntityForUpdate(updateDTO);
            Patient savedPatient = patientService.updatePatient(patientId, updatedPatient);
            PatientResponseDTO responseDTO = new PatientResponseDTO(savedPatient);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update patient medical history
     * Requirements: 1.3
     */
    @PutMapping("/{patientId}/medical-history")
    public ResponseEntity<PatientResponseDTO> updateMedicalHistory(
            @PathVariable Long patientId,
            @RequestBody String medicalHistory) {
        try {
            Patient updatedPatient = patientService.updateMedicalHistory(patientId, medicalHistory);
            PatientResponseDTO responseDTO = new PatientResponseDTO(updatedPatient);
            return new ResponseEntity<>(responseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Search patients with filters and pagination
     * Requirements: 1.1, 1.4, 1.5
     */
    @GetMapping("/search")
    public ResponseEntity<Page<PatientResponseDTO>> searchPatients(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String contactInfo,
            @RequestParam(required = false) Gender gender,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) RegistrationType registrationType,
            @RequestParam(required = false) String address,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "registrationDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Patient> patients = patientService.searchPatients(
                name, contactInfo, gender, minAge, maxAge, registrationType, address, pageable);
            
            Page<PatientResponseDTO> responseDTOs = patients.map(PatientResponseDTO::new);
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get all patients with pagination
     * Requirements: 1.1
     */
    @GetMapping
    public ResponseEntity<Page<PatientResponseDTO>> getAllPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "registrationDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Patient> patients = patientService.getAllPatients(pageable);
            Page<PatientResponseDTO> responseDTOs = patients.map(PatientResponseDTO::new);
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get patients by registration type
     * Requirements: 1.4, 1.5
     */
    @GetMapping("/registration-type/{registrationType}")
    public ResponseEntity<List<PatientResponseDTO>> getPatientsByRegistrationType(
            @PathVariable RegistrationType registrationType) {
        try {
            List<Patient> patients = patientService.getPatientsByRegistrationType(registrationType);
            List<PatientResponseDTO> responseDTOs = patients.stream()
                .map(PatientResponseDTO::new)
                .collect(Collectors.toList());
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get recent patient registrations
     * Requirements: 1.1
     */
    @GetMapping("/recent")
    public ResponseEntity<Page<PatientResponseDTO>> getRecentRegistrations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Patient> patients = patientService.getRecentRegistrations(pageable);
            Page<PatientResponseDTO> responseDTOs = patients.map(PatientResponseDTO::new);
            return new ResponseEntity<>(responseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Check if patient exists by contact info
     * Requirements: 1.1
     */
    @GetMapping("/exists/contact/{contactInfo}")
    public ResponseEntity<Boolean> patientExistsByContactInfo(@PathVariable String contactInfo) {
        try {
            boolean exists = patientService.patientExistsByContactInfo(contactInfo);
            return new ResponseEntity<>(exists, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Helper methods for DTO conversion
    private Patient convertToEntity(PatientRegistrationDTO dto) {
        return new Patient(
            dto.getName(),
            dto.getAge(),
            dto.getGender(),
            dto.getContactInfo(),
            dto.getAddress(),
            dto.getMedicalHistory(),
            dto.getRegistrationType()
        );
    }
    
    private Patient convertToEntityForUpdate(PatientUpdateDTO dto) {
        Patient patient = new Patient();
        patient.setName(dto.getName());
        patient.setAge(dto.getAge());
        patient.setGender(dto.getGender());
        patient.setContactInfo(dto.getContactInfo());
        patient.setAddress(dto.getAddress());
        return patient;
    }
}