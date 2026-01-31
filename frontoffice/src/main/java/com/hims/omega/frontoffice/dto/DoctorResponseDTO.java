package com.hims.omega.frontoffice.dto;

public class DoctorResponseDTO {
    
    private Long doctorId;
    private String name;
    private String specialization;
    private String contactInfo;
    private Boolean isAvailable;
    
    // Constructors
    public DoctorResponseDTO() {}
    
    public DoctorResponseDTO(Long doctorId, String name, String specialization, 
                           String contactInfo, Boolean isAvailable) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.contactInfo = contactInfo;
        this.isAvailable = isAvailable;
    }
    
    // Getters and Setters
    public Long getDoctorId() {
        return doctorId;
    }
    
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }
    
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