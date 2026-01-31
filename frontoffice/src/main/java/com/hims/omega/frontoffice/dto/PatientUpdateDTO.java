package com.hims.omega.frontoffice.dto;

import com.hims.omega.frontoffice.entity.Gender;
import jakarta.validation.constraints.*;

/**
 * DTO for patient update requests
 * Requirements: 1.2, 1.3
 */
public class PatientUpdateDTO {
    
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
    
    // Constructors
    public PatientUpdateDTO() {}
    
    public PatientUpdateDTO(String name, Integer age, Gender gender, 
                          String contactInfo, String address) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contactInfo = contactInfo;
        this.address = address;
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
}