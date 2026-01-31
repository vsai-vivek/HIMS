package com.hims.omega.frontoffice.repository;

import com.hims.omega.frontoffice.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    
    // Basic queries
    List<Doctor> findByIsAvailable(Boolean isAvailable);
    
    List<Doctor> findBySpecialization(String specialization);
    
    List<Doctor> findByNameContainingIgnoreCase(String name);
    
    // Available doctors by specialization
    @Query("SELECT d FROM Doctor d WHERE d.specialization = :specialization AND d.isAvailable = true")
    List<Doctor> findAvailableDoctorsBySpecialization(@Param("specialization") String specialization);
    
    // Search doctors
    @Query("SELECT d FROM Doctor d WHERE " +
           "LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.specialization) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Doctor> searchDoctors(@Param("keyword") String keyword);
    
    // Check if doctor exists by name and specialization
    boolean existsByNameAndSpecialization(String name, String specialization);
}