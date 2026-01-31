package com.hims.omega.frontoffice.service;

import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.entity.RegistrationType;
import com.hims.omega.frontoffice.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PatientService {
    
    private final PatientRepository patientRepository;
    
    @Autowired
    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }
    
    /**
     * Register a new patient with comprehensive validation
     * Supports both walk-in and online registration types
     * Requirements: 1.1, 1.2, 1.4, 1.5
     */
    public Patient registerPatient(Patient patient) {
     //   validatePatientData(patient);
        
        // Check for potential duplicates
        List<Patient> duplicates = patientRepository.findPotentialDuplicatesForNewPatient(
            patient.getName(), patient.getContactInfo());
        
        if (!duplicates.isEmpty()) {
            throw new IllegalArgumentException(
                "Patient with same name and contact info already exists. Patient ID: " + 
                duplicates.get(0).getPatientId());
        }
        
        // Set registration date if not already set
        if (patient.getRegistrationDate() == null) {
            patient.setRegistrationDate(LocalDateTime.now());
        }
        
        // Validate registration type
        if (patient.getRegistrationType() == null) {
            throw new IllegalArgumentException("Registration type is required");
        }
        
        return patientRepository.save(patient);
    }
    
    /**
     * Register a walk-in patient
     * Requirements: 1.4
     */
    public Patient registerWalkInPatient(String name, Integer age, 
                                       com.hims.omega.frontoffice.entity.Gender gender,
                                       String contactInfo, String address, 
                                       String medicalHistory) {
        Patient patient = new Patient(name, age, gender, contactInfo, address, 
                                    medicalHistory, RegistrationType.WALK_IN);
        return registerPatient(patient);
    }
    
    /**
     * Register an online patient
     * Requirements: 1.5
     */
    public Patient registerOnlinePatient(String name, Integer age, 
                                       com.hims.omega.frontoffice.entity.Gender gender,
                                       String contactInfo, String address, 
                                       String medicalHistory) {
        Patient patient = new Patient(name, age, gender, contactInfo, address, 
                                    medicalHistory, RegistrationType.ONLINE);
        return registerPatient(patient);
    }
    
    /**
     * Update patient information with validation
     * Requirements: 1.2, 1.3
     */
    public Patient updatePatient(Long patientId, Patient updatedPatient) {
        Optional<Patient> existingPatientOpt = patientRepository.findById(patientId);
        
        if (existingPatientOpt.isEmpty()) {
            throw new IllegalArgumentException("Patient not found with ID: " + patientId);
        }
        
        Patient existingPatient = existingPatientOpt.get();
        
        // Validate updated data
        validatePatientData(updatedPatient);
        
        // Check for duplicates excluding current patient
        if (!existingPatient.getContactInfo().equals(updatedPatient.getContactInfo()) ||
            !existingPatient.getName().equalsIgnoreCase(updatedPatient.getName())) {
            
            List<Patient> duplicates = patientRepository.findPotentialDuplicates(
                updatedPatient.getName(), updatedPatient.getContactInfo(), patientId);
            
            if (!duplicates.isEmpty()) {
                throw new IllegalArgumentException(
                    "Another patient with same name and contact info already exists");
            }
        }
        
        // Update fields
        existingPatient.setName(updatedPatient.getName());
        existingPatient.setAge(updatedPatient.getAge());
        existingPatient.setGender(updatedPatient.getGender());
        existingPatient.setContactInfo(updatedPatient.getContactInfo());
        existingPatient.setAddress(updatedPatient.getAddress());
        
        return patientRepository.save(existingPatient);
    }
    
    /**
     * Update patient medical history
     * Requirements: 1.3
     */
    public Patient updateMedicalHistory(Long patientId, String medicalHistory) {
        Optional<Patient> patientOpt = patientRepository.findById(patientId);
        
        if (patientOpt.isEmpty()) {
            throw new IllegalArgumentException("Patient not found with ID: " + patientId);
        }
        
        Patient patient = patientOpt.get();
        patient.setMedicalHistory(medicalHistory);
        
        return patientRepository.save(patient);
    }
    
    /**
     * Find patient by ID
     * Requirements: 1.1
     */
    @Transactional(readOnly = true)
    public Optional<Patient> findPatientById(Long patientId) {
        return patientRepository.findById(patientId);
    }
    
    /**
     * Find patient by contact information
     * Requirements: 1.1
     */
    @Transactional(readOnly = true)
    public Optional<Patient> findPatientByContactInfo(String contactInfo) {
        return patientRepository.findByContactInfo(contactInfo);
    }
    
    /**
     * Search patients with filters and pagination
     * Requirements: 1.1, 1.4, 1.5
     */
    @Transactional(readOnly = true)
    public Page<Patient> searchPatients(String name, String contactInfo, 
                                      com.hims.omega.frontoffice.entity.Gender gender,
                                      Integer minAge, Integer maxAge, 
                                      RegistrationType registrationType, 
                                      String address, Pageable pageable) {
        return patientRepository.findPatientsWithFilters(
            name, contactInfo, gender, minAge, maxAge, registrationType, address, pageable);
    }
    
    /**
     * Get all patients (with pagination)
     * Requirements: 1.1
     */
    @Transactional(readOnly = true)
    public Page<Patient> getAllPatients(Pageable pageable) {
        return patientRepository.findAll(pageable);
    }
    
    /**
     * Get patients by registration type
     * Requirements: 1.4, 1.5
     */
    @Transactional(readOnly = true)
    public List<Patient> getPatientsByRegistrationType(RegistrationType registrationType) {
        return patientRepository.findByRegistrationType(registrationType);
    }
    
    /**
     * Get recent patient registrations
     * Requirements: 1.1
     */
    @Transactional(readOnly = true)
    public Page<Patient> getRecentRegistrations(Pageable pageable) {
        return patientRepository.findRecentRegistrations(pageable);
    }
    
    /**
     * Check if patient exists by contact info
     * Requirements: 1.1
     */
    @Transactional(readOnly = true)
    public boolean patientExistsByContactInfo(String contactInfo) {
        return patientRepository.existsByContactInfo(contactInfo);
    }
    
    /**
     * Generate unique patient ID (handled by database auto-generation)
     * Requirements: 1.2
     */
    public Long generateUniquePatientId() {
        // Patient ID is auto-generated by the database using IDENTITY strategy
        // This method is for future extensibility if custom ID generation is needed
        return null; // Database handles ID generation
    }
    
    /**
     * Validate patient data according to business rules
     * Requirements: 1.1, 1.2, 1.3
     */
    private void validatePatientData(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient data cannot be null");
        }
        
        if (patient.getName() == null || patient.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name is required");
        }
        
        if (patient.getAge() == null || patient.getAge() < 0 || patient.getAge() > 150) {
            throw new IllegalArgumentException("Valid patient age is required (0-150)");
        }
        
        if (patient.getGender() == null) {
            throw new IllegalArgumentException("Patient gender is required");
        }
        
        if (patient.getContactInfo() == null || patient.getContactInfo().trim().isEmpty()) {
            throw new IllegalArgumentException("Patient contact information is required");
        }
        
        if (patient.getAddress() == null || patient.getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Patient address is required");
        }
        
        // Validate contact info format (basic validation)
        String contactInfo = patient.getContactInfo().trim();
        if (contactInfo.length() < 10) {
            throw new IllegalArgumentException("Contact information must be at least 10 characters");
        }
    }
}