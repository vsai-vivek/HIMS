package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.Gender;
import com.hims.omega.frontoffice.entity.RegistrationType;
import jakarta.validation.constraints.*;

/**
 * DTO for patient registration requests
 * Requirements: 1.1, 1.4, 1.5
 */
public class PatientRegistrationDTO {
    
    @NotBlank(message = "Patient name is required")
    @Size(max = 100, message = "Patient name must not exceed 100 characters")
    private String name;
    
    @NotNull(message = "Patient age is required")
    @Min(value = 0, message = "Age must be non-negative")
    @Max(value = 150, message = "Age must be realistic")
    private Integer age;
    
    @NotNull(message = "Gender is required")
    private Gender gender;
    
    @NotBlank(message = "Contact information is required")
    @Size(max = 50, message = "Contact info must not exceed 50 characters")
    private String contactInfo;
    
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;
    
    private String medicalHistory;
    
    @NotNull(message = "Registration type is required")
    private RegistrationType registrationType;
    
    // Constructors
    public PatientRegistrationDTO() {}
    
    public PatientRegistrationDTO(String name, Integer age, Gender gender, 
                                String contactInfo, String address, 
                                String medicalHistory, RegistrationType registrationType) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contactInfo = contactInfo;
        this.address = address;
        this.medicalHistory = medicalHistory;
        this.registrationType = registrationType;
    }
    
    // Getters and Setters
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
    
    public RegistrationType getRegistrationType() {
        return registrationType;
    }
    
    public void setRegistrationType(RegistrationType registrationType) {
        this.registrationType = registrationType;
    }
}