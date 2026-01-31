package com.hims.omega.frontoffice.repository;

import com.hims.omega.frontoffice.entity.Appointment;
import com.hims.omega.frontoffice.entity.AppointmentStatus;
import com.hims.omega.frontoffice.entity.Doctor;
import com.hims.omega.frontoffice.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Basic queries by status
    List<Appointment> findByStatus(AppointmentStatus status);

    Page<Appointment> findByStatus(AppointmentStatus status, Pageable pageable);

    List<Appointment> findByStatusIn(List<AppointmentStatus> statuses);

    // Patient-specific queries
    List<Appointment> findByPatient(Patient patient);

    List<Appointment> findByPatientOrderByAppointmentDateTimeDesc(Patient patient);

    @Query("SELECT a FROM Appointment a WHERE a.patient.patientId = :patientId ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findByPatientId(@Param("patientId") Long patientId);

    // Doctor-specific queries
    List<Appointment> findByDoctor(Doctor doctor);

    List<Appointment> findByDoctorOrderByAppointmentDateTime(Doctor doctor);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.doctorId = :doctorId ORDER BY a.appointmentDateTime")
    List<Appointment> findByDoctorId(@Param("doctorId") Long doctorId);

    // Doctor availability and conflict detection queries
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime BETWEEN :startTime AND :endTime AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS')")
    List<Appointment> findConflictingAppointments(
            @Param("doctorId") Long doctorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT a FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime BETWEEN :startTime AND :endTime AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS') AND " +
            "a.appointmentId != :excludeAppointmentId")
    List<Appointment> findConflictingAppointmentsExcluding(
            @Param("doctorId") Long doctorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeAppointmentId") Long excludeAppointmentId);

    // Check if doctor is available at specific time
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN false ELSE true END FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime = :appointmentDateTime AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS')")
    boolean isDoctorAvailableAt(
            @Param("doctorId") Long doctorId,
            @Param("appointmentDateTime") LocalDateTime appointmentDateTime);

    // Date range queries
    List<Appointment> findByAppointmentDateTimeBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT a FROM Appointment a WHERE " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findAppointmentsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate AND " +
            "a.status = :status " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findByDoctorAndDateRangeAndStatus(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") AppointmentStatus status);

    // Today's appointments - FIXED: Use date range instead of FUNCTION('DATE')
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.appointmentDateTime >= :startOfDay " +
            "AND a.appointmentDateTime < :endOfDay " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findTodaysAppointments( @Param("startOfDay") LocalDateTime startOfDay,
                                              @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT a FROM Appointment a " +
            "WHERE a.doctor.doctorId = :doctorId " +
            "AND a.appointmentDateTime >= :startOfDay " +
            "AND a.appointmentDateTime < :endOfDay " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findTodaysAppointmentsByDoctor(
            @Param("doctorId") Long doctorId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay);  // Upcoming appointments
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.appointmentDateTime > CURRENT_TIMESTAMP AND " +
            "a.status = 'SCHEDULED' " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findUpcomingAppointments();

    @Query("SELECT a FROM Appointment a WHERE " +
            "a.patient.patientId = :patientId AND " +
            "a.appointmentDateTime > CURRENT_TIMESTAMP AND " +
            "a.status = 'SCHEDULED' " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findUpcomingAppointmentsByPatient(@Param("patientId") Long patientId);

    // OPD Token queries
    Optional<Appointment> findByOpdToken(String opdToken);

    boolean existsByOpdToken(String opdToken);

    // FIXED: Use date range instead of FUNCTION('DATE')
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.opdToken IS NOT NULL AND " +
            "a.appointmentDateTime >= :startOfDay AND " +
            "a.appointmentDateTime < :endOfDay " +
            "ORDER BY a.createdDate")
    List<Appointment> findTodaysAppointmentsWithTokens( @Param("startOfDay") LocalDateTime startOfDay,
                                                        @Param("endOfDay") LocalDateTime endOfDay);

    // Consultation room queries
    List<Appointment> findByConsultationRoom(String consultationRoom);

    @Query("SELECT a FROM Appointment a WHERE " +
            "a.consultationRoom = :consultationRoom AND " +
            "a.appointmentDateTime BETWEEN :startTime AND :endTime AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS')")
    List<Appointment> findByConsultationRoomAndTimeRange(
            @Param("consultationRoom") String consultationRoom,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    // Statistics queries
    @Query("SELECT COUNT(a) FROM Appointment a WHERE " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate")
    Long countAppointmentsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a.status, COUNT(a) FROM Appointment a WHERE " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate " +
            "GROUP BY a.status")
    List<Object[]> countAppointmentsByStatusAndDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT d.name, COUNT(a) FROM Appointment a JOIN a.doctor d WHERE " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate " +
            "GROUP BY d.doctorId, d.name " +
            "ORDER BY COUNT(a) DESC")
    List<Object[]> countAppointmentsByDoctorAndDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // No-show and cancellation queries
    @Query("SELECT COUNT(a) FROM Appointment a WHERE " +
            "a.status = 'CANCELLED' AND " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate")
    Long countCancelledAppointmentsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE " +
            "a.status = 'COMPLETED' AND " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate")
    Long countCompletedAppointmentsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // Find available time slots (helper for scheduling)
    // FIXED: Accept startDate and endDate parameters instead of using FUNCTION('DATE')
    @Query("SELECT a.appointmentDateTime FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime >= :startDate AND " +
            "a.appointmentDateTime < :endDate AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS') " +
            "ORDER BY a.appointmentDateTime")
    List<LocalDateTime> findBookedTimeSlotsByDoctorAndDate(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // Recent appointments for patient history
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.patient.patientId = :patientId AND " +
            "a.status = 'COMPLETED' " +
            "ORDER BY a.appointmentDateTime DESC")
    Page<Appointment> findCompletedAppointmentsByPatient(
            @Param("patientId") Long patientId,
            Pageable pageable);

    // Overdue appointments (past scheduled time but still in SCHEDULED status)
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.appointmentDateTime < CURRENT_TIMESTAMP AND " +
            "a.status = 'SCHEDULED'")
    List<Appointment> findOverdueAppointments();

    // Enhanced doctor availability queries for better scheduling support

    /**
     * Find all available time slots for a doctor on a specific date
     * This method returns time slots that are NOT booked by checking against existing appointments
     * Requirement 2.1: Validate date and time availability against doctor schedules
     * FIXED: Accept startDate and endDate parameters
     */
    @Query("SELECT DISTINCT FUNCTION('TIME', a.appointmentDateTime) FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime >= :startDate AND " +
            "a.appointmentDateTime < :endDate AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS') " +
            "ORDER BY FUNCTION('TIME', a.appointmentDateTime)")
    List<String> findBookedTimeSlotsByDoctorAndDateAsStrings(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Check if a specific time slot is available for a doctor
     * Requirement 2.1: Validate date and time availability against doctor schedules
     * Requirement 2.4: Prevent double-booking
     */
    @Query("SELECT CASE WHEN COUNT(a) = 0 THEN true ELSE false END FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime BETWEEN :startTime AND :endTime AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS')")
    boolean isTimeSlotAvailable(
            @Param("doctorId") Long doctorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * Find alternative available slots for a doctor around a requested time
     * Requirement 2.4: Suggest alternative slots when conflicts occur
     */
    @Query("SELECT a.appointmentDateTime FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime BETWEEN :startRange AND :endRange AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS') " +
            "ORDER BY ABS(TIMESTAMPDIFF(MINUTE, a.appointmentDateTime, :preferredTime))")
    List<LocalDateTime> findNearestBookedSlots(
            @Param("doctorId") Long doctorId,
            @Param("startRange") LocalDateTime startRange,
            @Param("endRange") LocalDateTime endRange,
            @Param("preferredTime") LocalDateTime preferredTime);

    /**
     * Get doctor's daily schedule with all appointments
     * Requirement 2.3: Integrate with doctor availability calendars
     * FIXED: Accept startDate and endDate parameters
     */
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime >= :startDate AND " +
            "a.appointmentDateTime < :endDate AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED') " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findDoctorDailySchedule(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find appointments by multiple status values with pagination
     * Enhanced appointment status filtering
     */
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.status IN :statuses " +
            "ORDER BY a.appointmentDateTime DESC")
    Page<Appointment> findByStatusInWithPagination(
            @Param("statuses") List<AppointmentStatus> statuses,
            Pageable pageable);

    /**
     * Find appointments by doctor and status with date range
     * Enhanced filtering for doctor-specific appointment management
     */
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.status IN :statuses AND " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate " +
            "ORDER BY a.appointmentDateTime")
    List<Appointment> findByDoctorAndStatusInAndDateRange(
            @Param("doctorId") Long doctorId,
            @Param("statuses") List<AppointmentStatus> statuses,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Check for scheduling conflicts when updating an appointment
     * Requirement 2.4: Prevent double-booking during appointment modifications
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime BETWEEN :startTime AND :endTime AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS') AND " +
            "a.appointmentId != :excludeAppointmentId")
    boolean hasSchedulingConflictForUpdate(
            @Param("doctorId") Long doctorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeAppointmentId") Long excludeAppointmentId);

    /**
     * Find available doctors for a specific time slot
     * Requirement 2.4: Suggest alternative slots (alternative doctors)
     */
    @Query("SELECT DISTINCT d FROM Doctor d WHERE " +
            "d.isAvailable = true AND " +
            "d.doctorId NOT IN (" +
            "    SELECT a.doctor.doctorId FROM Appointment a WHERE " +
            "    a.appointmentDateTime BETWEEN :startTime AND :endTime AND " +
            "    a.status IN ('SCHEDULED', 'IN_PROGRESS')" +
            ")")
    List<Doctor> findAvailableDoctorsForTimeSlot(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * Get appointment count by doctor for load balancing
     * Requirement 2.3: Support for doctor availability management
     * FIXED: Accept startDate and endDate parameters
     */
    @Query("SELECT d.doctorId, d.name, COUNT(a) as appointmentCount FROM Doctor d " +
            "LEFT JOIN Appointment a ON d.doctorId = a.doctor.doctorId AND " +
            "a.appointmentDateTime >= :startDate AND " +
            "a.appointmentDateTime < :endDate AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS') " +
            "WHERE d.isAvailable = true " +
            "GROUP BY d.doctorId, d.name " +
            "ORDER BY appointmentCount ASC")
    List<Object[]> findDoctorAppointmentLoadForDate(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find gaps in doctor's schedule for suggesting available slots
     * Requirement 2.4: Suggest alternative slots
     * FIXED: Simplified query - removed problematic LEAD window function
     * Use this with service layer logic to calculate gaps
     */
    @Query("SELECT a.appointmentDateTime FROM Appointment a WHERE " +
            "a.doctor.doctorId = :doctorId AND " +
            "a.appointmentDateTime >= :startDate AND " +
            "a.appointmentDateTime < :endDate AND " +
            "a.status IN ('SCHEDULED', 'IN_PROGRESS') " +
            "ORDER BY a.appointmentDateTime")
    List<LocalDateTime> findScheduleGapsForDoctor(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}