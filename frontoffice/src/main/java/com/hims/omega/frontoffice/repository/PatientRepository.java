package com.hims.omega.frontoffice.repository;

import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.entity.Gender;
import com.hims.omega.frontoffice.entity.RegistrationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    
    // Basic search by contact information
    Optional<Patient> findByContactInfo(String contactInfo);
    
    List<Patient> findByContactInfoContainingIgnoreCase(String contactInfo);
    
    // Search by demographics
    List<Patient> findByName(String name);
    
    List<Patient> findByNameContainingIgnoreCase(String name);
    
    List<Patient> findByGender(Gender gender);
    
    List<Patient> findByAgeBetween(Integer minAge, Integer maxAge);
    
    List<Patient> findByRegistrationType(RegistrationType registrationType);
    
    // Address-based search
    List<Patient> findByAddressContainingIgnoreCase(String address);
    
    // Registration date queries
    List<Patient> findByRegistrationDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Patient> findByRegistrationDateAfter(LocalDateTime date);
    
    // Combined search queries with pagination
    @Query("SELECT p FROM Patient p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:contactInfo IS NULL OR LOWER(p.contactInfo) LIKE LOWER(CONCAT('%', :contactInfo, '%'))) AND " +
           "(:gender IS NULL OR p.gender = :gender) AND " +
           "(:minAge IS NULL OR p.age >= :minAge) AND " +
           "(:maxAge IS NULL OR p.age <= :maxAge) AND " +
           "(:registrationType IS NULL OR p.registrationType = :registrationType) AND " +
           "(:address IS NULL OR LOWER(p.address) LIKE LOWER(CONCAT('%', :address, '%')))")
    Page<Patient> findPatientsWithFilters(
            @Param("name") String name,
            @Param("contactInfo") String contactInfo,
            @Param("gender") Gender gender,
            @Param("minAge") Integer minAge,
            @Param("maxAge") Integer maxAge,
            @Param("registrationType") RegistrationType registrationType,
            @Param("address") String address,
            Pageable pageable);
    
    // Search for patients with medical history
    @Query("SELECT p FROM Patient p WHERE p.medicalHistory IS NOT NULL AND p.medicalHistory != ''")
    List<Patient> findPatientsWithMedicalHistory();
    
    @Query("SELECT p FROM Patient p WHERE " +
           "p.medicalHistory IS NOT NULL AND " +
           "LOWER(p.medicalHistory) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Patient> findByMedicalHistoryContaining(@Param("keyword") String keyword);
    
    // Registration statistics queries
    @Query("SELECT COUNT(p) FROM Patient p WHERE p.registrationDate BETWEEN :startDate AND :endDate")
    Long countPatientsByRegistrationDateBetween(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT p.registrationType, COUNT(p) FROM Patient p " +
           "WHERE p.registrationDate BETWEEN :startDate AND :endDate " +
           "GROUP BY p.registrationType")
    List<Object[]> countPatientsByRegistrationTypeAndDateRange(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT p.gender, COUNT(p) FROM Patient p " +
           "WHERE p.registrationDate BETWEEN :startDate AND :endDate " +
           "GROUP BY p.gender")
    List<Object[]> countPatientsByGenderAndDateRange(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);
    
    // Age group statistics
    @Query("SELECT " +
           "CASE " +
           "WHEN p.age < 18 THEN 'Minor' " +
           "WHEN p.age BETWEEN 18 AND 65 THEN 'Adult' " +
           "ELSE 'Senior' " +
           "END as ageGroup, " +
           "COUNT(p) " +
           "FROM Patient p " +
           "WHERE p.registrationDate BETWEEN :startDate AND :endDate " +
           "GROUP BY " +
           "CASE " +
           "WHEN p.age < 18 THEN 'Minor' " +
           "WHEN p.age BETWEEN 18 AND 65 THEN 'Adult' " +
           "ELSE 'Senior' " +
           "END")
    List<Object[]> countPatientsByAgeGroupAndDateRange(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);
    
    // Recent registrations
    @Query("SELECT p FROM Patient p ORDER BY p.registrationDate DESC")
    Page<Patient> findRecentRegistrations(Pageable pageable);
    
    // Duplicate detection queries
    @Query("SELECT p FROM Patient p WHERE " +
           "LOWER(p.name) = LOWER(:name) AND " +
           "p.contactInfo = :contactInfo AND " +
           "p.patientId != :excludeId")
    List<Patient> findPotentialDuplicates(
            @Param("name") String name, 
            @Param("contactInfo") String contactInfo, 
            @Param("excludeId") Long excludeId);
    
    @Query("SELECT p FROM Patient p WHERE " +
           "LOWER(p.name) = LOWER(:name) AND " +
           "p.contactInfo = :contactInfo")
    List<Patient> findPotentialDuplicatesForNewPatient(
            @Param("name") String name, 
            @Param("contactInfo") String contactInfo);
    
    // Check if patient exists by unique identifiers
    boolean existsByContactInfo(String contactInfo);
    
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Patient p WHERE " +
           "LOWER(p.name) = LOWER(:name) AND p.contactInfo = :contactInfo")
    boolean existsByNameAndContactInfo(@Param("name") String name, @Param("contactInfo") String contactInfo);
}