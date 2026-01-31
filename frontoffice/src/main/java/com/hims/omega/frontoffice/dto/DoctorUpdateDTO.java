package com.hims.omega.frontoffice.dto;

import jakarta.validation.constraints.*;

public class DoctorUpdateDTO {
    
    @Size(max = 100, message = "Doctor name must not exceed 100 characters")
    private String name;
    
    @Size(max = 100, message = "Specialization must not exceed 100 characters")
    private String specialization;
    
    @Size(max = 50, message = "Contact info must not exceed 50 characters")
    private String contactInfo;
    
    private Boolean isAvailable;
    
    // Constructors
    public DoctorUpdateDTO() {}
    
    public DoctorUpdateDTO(String name, String specialization, String contactInfo, Boolean isAvailable) {
        this.name = name;
        this.specialization = specialization;
        this.contactInfo = contactInfo;
        this.isAvailable = isAvailable;
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public String getContactInfo() {
        return contactInfo;
    }
    
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
    
    public Boolean getIsAvailable() {
        return isAvailable;
    }
    
    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
}