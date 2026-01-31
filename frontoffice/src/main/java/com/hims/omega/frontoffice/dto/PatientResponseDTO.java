package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.Gender;
import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.entity.RegistrationType;
import java.time.LocalDateTime;

/**
 * DTO for patient response data
 * Requirements: 1.1, 1.2, 1.3
 */
public class PatientResponseDTO {
    
    private Long patientId;
    private String name;
    private Integer age;
    private Gender gender;
    private String contactInfo;
    private String address;
    private String medicalHistory;
    private LocalDateTime registrationDate;
    private RegistrationType registrationType;
    
    // Constructors
    public PatientResponseDTO() {}
    
    public PatientResponseDTO(Patient patient) {
        this.patientId = patient.getPatientId();
        this.name = patient.getName();
        this.age = patient.getAge();
        this.gender = patient.getGender();
        this.contactInfo = patient.getContactInfo();
        this.address = patient.getAddress();
        this.medicalHistory = patient.getMedicalHistory();
        this.registrationDate = patient.getRegistrationDate();
        this.registrationType = patient.getRegistrationType();
    }
    
    public PatientResponseDTO(Long patientId, String name, Integer age, Gender gender,
                            String contactInfo, String address, String medicalHistory,
                            LocalDateTime registrationDate, RegistrationType registrationType) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contactInfo = contactInfo;
        this.address = address;
        this.medicalHistory = medicalHistory;
        this.registrationDate = registrationDate;
        this.registrationType = registrationType;
    }
    
    // Getters and Setters
    public Long getPatientId() {
        return patientId;
    }
    
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getAge() {
        return age;
    }
    
    public void setAge(Integer age) {
        this.age = age;
    }
    
    public Gender getGender() {
        return gender;
    }
    
    public void setGender(Gender gender) {
        this.gender = gender;
    }
    
    public String getContactInfo() {
        return contactInfo;
    }
    
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getMedicalHistory() {
        return medicalHistory;
    }
    
    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }
    
    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    public RegistrationType getRegistrationType() {
        return registrationType;
    }
    
    public void setRegistrationType(RegistrationType registrationType) {
        this.registrationType = registrationType;
    }
}