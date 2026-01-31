package com.hims.omega.frontoffice.service;

import com.hims.omega.frontoffice.dto.DoctorRequestDTO;
import com.hims.omega.frontoffice.dto.DoctorResponseDTO;
import com.hims.omega.frontoffice.dto.DoctorUpdateDTO;
import com.hims.omega.frontoffice.entity.AuditLog;
import com.hims.omega.frontoffice.entity.Doctor;
import com.hims.omega.frontoffice.repository.AuditLogRepository;
import com.hims.omega.frontoffice.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class DoctorService {
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    // Create a new doctor
    public DoctorResponseDTO createDoctor(DoctorRequestDTO doctorRequest, String staffId) {
        // Check if doctor already exists
        if (doctorRepository.existsByNameAndSpecialization(
                doctorRequest.getName(), doctorRequest.getSpecialization())) {
            throw new IllegalArgumentException(
                "Doctor with name '" + doctorRequest.getName() + 
                "' and specialization '" + doctorRequest.getSpecialization() + "' already exists");
        }
        
        Doctor doctor = new Doctor();
        doctor.setName(doctorRequest.getName());
        doctor.setSpecialization(doctorRequest.getSpecialization());
        doctor.setContactInfo(doctorRequest.getContactInfo());
        doctor.setIsAvailable(doctorRequest.getIsAvailable());
        
        Doctor savedDoctor = doctorRepository.save(doctor);
        
        // Create audit log
        AuditLog auditLog = AuditLog.createCreateEntry(
            staffId, "DOCTOR", savedDoctor.getDoctorId().toString(), savedDoctor);
        auditLogRepository.save(auditLog);
        
        return convertToResponseDTO(savedDoctor);
    }
    
    // Get doctor by ID
    @Transactional(readOnly = true)
    public Optional<DoctorResponseDTO> getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .map(this::convertToResponseDTO);
    }
    
    // Get all doctors
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    // Get available doctors
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> getAvailableDoctors() {
        return doctorRepository.findByIsAvailable(true).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    // Get doctors by specialization
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> getDoctorsBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    // Get available doctors by specialization
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> getAvailableDoctorsBySpecialization(String specialization) {
        return doctorRepository.findAvailableDoctorsBySpecialization(specialization).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    // Search doctors
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> searchDoctors(String keyword) {
        return doctorRepository.searchDoctors(keyword).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    // Update doctor
    public DoctorResponseDTO updateDoctor(Long doctorId, DoctorUpdateDTO updateDTO, String staffId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));
        
        // Store old values for audit
        Doctor oldDoctor = new Doctor();
        oldDoctor.setDoctorId(doctor.getDoctorId());
        oldDoctor.setName(doctor.getName());
        oldDoctor.setSpecialization(doctor.getSpecialization());
        oldDoctor.setContactInfo(doctor.getContactInfo());
        oldDoctor.setIsAvailable(doctor.getIsAvailable());
        
        // Update fields if provided
        if (updateDTO.getName() != null && !updateDTO.getName().trim().isEmpty()) {
            doctor.setName(updateDTO.getName());
        }
        if (updateDTO.getSpecialization() != null && !updateDTO.getSpecialization().trim().isEmpty()) {
            doctor.setSpecialization(updateDTO.getSpecialization());
        }
        if (updateDTO.getContactInfo() != null) {
            doctor.setContactInfo(updateDTO.getContactInfo());
        }
        if (updateDTO.getIsAvailable() != null) {
            doctor.setIsAvailable(updateDTO.getIsAvailable());
        }
        
        Doctor updatedDoctor = doctorRepository.save(doctor);
        
        // Create audit log
        AuditLog auditLog = AuditLog.createUpdateEntry(
            staffId, "DOCTOR", updatedDoctor.getDoctorId().toString(), oldDoctor, updatedDoctor);
        auditLogRepository.save(auditLog);
        
        return convertToResponseDTO(updatedDoctor);
    }
    
    // Update doctor availability
    public DoctorResponseDTO updateDoctorAvailability(Long doctorId, Boolean isAvailable, String staffId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));
        
        Boolean oldAvailability = doctor.getIsAvailable();
        doctor.setIsAvailable(isAvailable);
        
        Doctor updatedDoctor = doctorRepository.save(doctor);
        
        // Create audit log
        AuditLog auditLog = AuditLog.createEntry(
            staffId, "UPDATE_AVAILABILITY", "DOCTOR", doctorId.toString(),
            "Changed availability from " + oldAvailability + " to " + isAvailable);
        auditLogRepository.save(auditLog);
        
        return convertToResponseDTO(updatedDoctor);
    }
    
    // Delete doctor (soft delete by setting availability to false)
    public void deleteDoctor(Long doctorId, String staffId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));
        
        // Store old values for audit
        Doctor oldDoctor = new Doctor();
        oldDoctor.setDoctorId(doctor.getDoctorId());
        oldDoctor.setName(doctor.getName());
        oldDoctor.setSpecialization(doctor.getSpecialization());
        oldDoctor.setContactInfo(doctor.getContactInfo());
        oldDoctor.setIsAvailable(doctor.getIsAvailable());
        
        // Soft delete by setting availability to false
        doctor.setIsAvailable(false);
        doctorRepository.save(doctor);
        
        // Create audit log
        AuditLog auditLog = AuditLog.createDeleteEntry(
            staffId, "DOCTOR", doctorId.toString(), oldDoctor);
        auditLogRepository.save(auditLog);
    }
    
    // Hard delete doctor (use with caution)
    public void hardDeleteDoctor(Long doctorId, String staffId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));
        
        // Create audit log before deletion
        AuditLog auditLog = AuditLog.createEntry(
            staffId, "HARD_DELETE", "DOCTOR", doctorId.toString(),
            "Permanently deleted doctor: " + doctor.getName());
        auditLogRepository.save(auditLog);
        
        doctorRepository.delete(doctor);
    }
    
    // Check if doctor exists
    @Transactional(readOnly = true)
    public boolean doctorExists(Long doctorId) {
        return doctorRepository.existsById(doctorId);
    }
    
    // Check if doctor exists by name and specialization
    @Transactional(readOnly = true)
    public boolean doctorExists(String name, String specialization) {
        return doctorRepository.existsByNameAndSpecialization(name, specialization);
    }
    
    // Get doctor count
    @Transactional(readOnly = true)
    public long getDoctorCount() {
        return doctorRepository.count();
    }
    
    // Get available doctor count
    @Transactional(readOnly = true)
    public long getAvailableDoctorCount() {
        return doctorRepository.findByIsAvailable(true).size();
    }
    
    // Convert entity to response DTO
    private DoctorResponseDTO convertToResponseDTO(Doctor doctor) {
        return new DoctorResponseDTO(
            doctor.getDoctorId(),
            doctor.getName(),
            doctor.getSpecialization(),
            doctor.getContactInfo(),
            doctor.getIsAvailable()
        );
    }
    
    // Convert request DTO to entity
    private Doctor convertToEntity(DoctorRequestDTO requestDTO) {
        Doctor doctor = new Doctor();
        doctor.setName(requestDTO.getName());
        doctor.setSpecialization(requestDTO.getSpecialization());
        doctor.setContactInfo(requestDTO.getContactInfo());
        doctor.setIsAvailable(requestDTO.getIsAvailable());
        return doctor;
    }
}