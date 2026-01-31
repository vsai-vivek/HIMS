package com.hims.omega.frontoffice.service;

import com.hims.omega.frontoffice.entity.Appointment;
import com.hims.omega.frontoffice.entity.AppointmentStatus;
import com.hims.omega.frontoffice.entity.Doctor;
import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.repository.AppointmentRepository;
import com.hims.omega.frontoffice.repository.DoctorRepository;
import com.hims.omega.frontoffice.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    // Standard appointment duration in minutes
    private static final int APPOINTMENT_DURATION_MINUTES = 30;

    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    /**
     * Create a new appointment with conflict detection
     * Requirements: 2.1, 2.4
     */
    public Appointment createAppointment(Long patientId, Long doctorId,
                                         LocalDateTime appointmentDateTime,
                                         String consultationRoom) {
        // Validate input parameters
        validateAppointmentCreationInput(patientId, doctorId, appointmentDateTime);

        // Fetch patient and doctor
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + patientId));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));

        // Check doctor availability
        if (!doctor.getIsAvailable()) {
            throw new IllegalArgumentException("Doctor is not available for appointments");
        }

        // Check for scheduling conflicts
        LocalDateTime endTime = appointmentDateTime.plusMinutes(APPOINTMENT_DURATION_MINUTES);
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointments(
                doctorId, appointmentDateTime, endTime);

        if (!conflicts.isEmpty()) {
            List<LocalDateTime> alternatives = suggestAlternativeSlots(doctorId, appointmentDateTime);
            throw new IllegalArgumentException(
                    "Doctor is not available at the requested time. Suggested alternatives: " +
                            alternatives.toString());
        }

        // Create and save appointment
        Appointment appointment = new Appointment(patient, doctor, appointmentDateTime, consultationRoom);
        appointment.scheduleAppointment();

        return appointmentRepository.save(appointment);
    }

    /**
     * Update an existing appointment with conflict detection
     * Requirements: 2.2, 2.4
     */
    public Appointment updateAppointment(Long appointmentId, LocalDateTime newDateTime,
                                         String newConsultationRoom) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + appointmentId));

        if (!appointment.canBeModified()) {
            throw new IllegalStateException("Appointment cannot be modified in current status: " +
                    appointment.getStatus());
        }

        // If datetime is being changed, check for conflicts
        if (newDateTime != null && !newDateTime.equals(appointment.getAppointmentDateTime())) {
            validateAppointmentDateTime(newDateTime);

            LocalDateTime endTime = newDateTime.plusMinutes(APPOINTMENT_DURATION_MINUTES);
            boolean hasConflict = appointmentRepository.hasSchedulingConflictForUpdate(
                    appointment.getDoctor().getDoctorId(), newDateTime, endTime, appointmentId);

            if (hasConflict) {
                List<LocalDateTime> alternatives = suggestAlternativeSlots(
                        appointment.getDoctor().getDoctorId(), newDateTime);
                throw new IllegalArgumentException(
                        "Doctor is not available at the new requested time. Suggested alternatives: " +
                                alternatives.toString());
            }

            appointment.setAppointmentDateTime(newDateTime);
        }

        if (newConsultationRoom != null) {
            appointment.setConsultationRoom(newConsultationRoom);
        }

        return appointmentRepository.save(appointment);
    }

    /**
     * Cancel an appointment
     * Requirements: 2.2
     */
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + appointmentId));

        appointment.cancelAppointment();
        return appointmentRepository.save(appointment);
    }

    /**
     * Start consultation for an appointment
     * Requirements: 2.5
     */
    public Appointment startConsultation(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + appointmentId));

        appointment.startConsultation();
        return appointmentRepository.save(appointment);
    }

    /**
     * Complete an appointment
     * Requirements: 2.5
     */
    public Appointment completeAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + appointmentId));

        appointment.completeAppointment();
        return appointmentRepository.save(appointment);
    }

    /**
     * Check doctor availability for a specific time slot
     * Requirements: 2.1, 2.3
     */
    @Transactional(readOnly = true)
    public boolean isDoctorAvailable(Long doctorId, LocalDateTime appointmentDateTime) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));

        if (!doctor.getIsAvailable()) {
            return false;
        }

        LocalDateTime endTime = appointmentDateTime.plusMinutes(APPOINTMENT_DURATION_MINUTES);
        return appointmentRepository.isTimeSlotAvailable(doctorId, appointmentDateTime, endTime);
    }

    /**
     * Get doctor's daily schedule
     * Requirements: 2.3
     * UPDATED: Now uses date range instead of single date
     */
    @Transactional(readOnly = true)
    public List<Appointment> getDoctorDailySchedule(Long doctorId, LocalDateTime date) {
        LocalDateTime[] range = getDayRange(date);
        return appointmentRepository.findDoctorDailySchedule(doctorId, range[0], range[1]);
    }

    /**
     * Suggest alternative appointment slots when conflicts occur
     * Requirements: 2.4
     */
    @Transactional(readOnly = true)
    public List<LocalDateTime> suggestAlternativeSlots(Long doctorId, LocalDateTime preferredTime) {
        List<LocalDateTime> alternatives = new ArrayList<>();

        // Check slots around the preferred time (±2 hours)
        LocalDateTime searchStart = preferredTime.minusHours(2);
        LocalDateTime searchEnd = preferredTime.plusHours(2);

        // Generate potential time slots (every 30 minutes)
        LocalDateTime currentSlot = searchStart;
        while (currentSlot.isBefore(searchEnd)) {
            if (currentSlot.isAfter(LocalDateTime.now()) &&
                    isDoctorAvailable(doctorId, currentSlot)) {
                alternatives.add(currentSlot);
                if (alternatives.size() >= 5) { // Limit to 5 suggestions
                    break;
                }
            }
            currentSlot = currentSlot.plusMinutes(30);
        }

        return alternatives;
    }

    /**
     * Find available doctors for a specific time slot
     * Requirements: 2.4
     */
    @Transactional(readOnly = true)
    public List<Doctor> findAvailableDoctors(LocalDateTime appointmentDateTime) {
        LocalDateTime endTime = appointmentDateTime.plusMinutes(APPOINTMENT_DURATION_MINUTES);
        return appointmentRepository.findAvailableDoctorsForTimeSlot(appointmentDateTime, endTime);
    }

    /**
     * Get appointments by patient
     * Requirements: 2.1
     */
    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    /**
     * Get appointments by doctor
     * Requirements: 2.1
     */
    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    /**
     * Get appointments by status
     * Requirements: 2.5
     */
    @Transactional(readOnly = true)
    public Page<Appointment> getAppointmentsByStatus(AppointmentStatus status, Pageable pageable) {
        return appointmentRepository.findByStatus(status, pageable);
    }

    /**
     * Get today's appointments
     * Requirements: 2.1
     */
    @Transactional(readOnly = true)
    public List<Appointment> getTodaysAppointments() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        return appointmentRepository.findTodaysAppointments(startOfDay,endOfDay);
    }

    /**
     * Get today's appointments for a specific doctor
     * Requirements: 2.1, 2.3
     */
    @Transactional(readOnly = true)
    public List<Appointment> getTodaysAppointmentsByDoctor(Long doctorId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        return appointmentRepository.findTodaysAppointmentsByDoctor(doctorId,startOfDay,endOfDay);
    }

    /**
     * Get upcoming appointments
     * Requirements: 2.1
     */
    @Transactional(readOnly = true)
    public List<Appointment> getUpcomingAppointments() {
        return appointmentRepository.findUpcomingAppointments();
    }

    /**
     * Get upcoming appointments for a patient
     * Requirements: 2.1
     */
    @Transactional(readOnly = true)
    public List<Appointment> getUpcomingAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findUpcomingAppointmentsByPatient(patientId);
    }

    /**
     * Get appointments in a date range
     * Requirements: 2.1
     */
    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findAppointmentsByDateRange(startDate, endDate);
    }

    /**
     * Find appointment by ID
     * Requirements: 2.1
     */
    @Transactional(readOnly = true)
    public Optional<Appointment> findAppointmentById(Long appointmentId) {
        return appointmentRepository.findById(appointmentId);
    }

    /**
     * Get overdue appointments (past scheduled time but still in SCHEDULED status)
     * Requirements: 2.5
     */
    @Transactional(readOnly = true)
    public List<Appointment> getOverdueAppointments() {
        return appointmentRepository.findOverdueAppointments();
    }

    /**
     * Get doctor appointment load for load balancing
     * Requirements: 2.3
     * UPDATED: Now uses date range instead of single date
     */
    @Transactional(readOnly = true)
    public List<Object[]> getDoctorAppointmentLoad(LocalDateTime date) {
        LocalDateTime[] range = getDayRange(date);
        return appointmentRepository.findDoctorAppointmentLoadForDate(range[0], range[1]);
    }

    /**
     * Get booked time slots for a doctor on a specific date
     * Requirements: 2.1, 2.3
     * NEW METHOD: Added to support scheduling UI
     */
    @Transactional(readOnly = true)
    public List<LocalDateTime> getBookedTimeSlots(Long doctorId, LocalDateTime date) {
        LocalDateTime[] range = getDayRange(date);
        return appointmentRepository.findBookedTimeSlotsByDoctorAndDate(doctorId, range[0], range[1]);
    }

    /**
     * Get booked time slots as strings for a doctor on a specific date
     * Requirements: 2.1, 2.3
     * NEW METHOD: Added to support scheduling UI with time-only display
     */
    @Transactional(readOnly = true)
    public List<String> getBookedTimeSlotsAsStrings(Long doctorId, LocalDateTime date) {
        LocalDateTime[] range = getDayRange(date);
        return appointmentRepository.findBookedTimeSlotsByDoctorAndDateAsStrings(doctorId, range[0], range[1]);
    }

    /**
     * Find available time slots (gaps) in doctor's schedule
     * Requirements: 2.4
     * NEW METHOD: Calculates gaps between appointments for suggesting available slots
     */
    @Transactional(readOnly = true)
    public List<TimeSlotGap> findAvailableTimeSlots(Long doctorId, LocalDateTime date) {
        LocalDateTime[] range = getDayRange(date);
        List<LocalDateTime> bookedSlots = appointmentRepository.findScheduleGapsForDoctor(
                doctorId, range[0], range[1]);

        List<TimeSlotGap> gaps = new ArrayList<>();

        // If no appointments, the entire day is available
        if (bookedSlots.isEmpty()) {
            gaps.add(new TimeSlotGap(range[0], range[1]));
            return gaps;
        }

        // Check gap before first appointment
        LocalDateTime firstAppointment = bookedSlots.get(0);
        if (firstAppointment.isAfter(range[0])) {
            gaps.add(new TimeSlotGap(range[0], firstAppointment));
        }

        // Find gaps between consecutive appointments
        for (int i = 0; i < bookedSlots.size() - 1; i++) {
            LocalDateTime currentEnd = bookedSlots.get(i).plusMinutes(APPOINTMENT_DURATION_MINUTES);
            LocalDateTime nextStart = bookedSlots.get(i + 1);

            // Only add gap if there's meaningful time between appointments (at least 30 minutes)
            if (currentEnd.plusMinutes(APPOINTMENT_DURATION_MINUTES).isBefore(nextStart) ||
                    currentEnd.plusMinutes(APPOINTMENT_DURATION_MINUTES).isEqual(nextStart)) {
                gaps.add(new TimeSlotGap(currentEnd, nextStart));
            }
        }

        // Check gap after last appointment
        LocalDateTime lastAppointmentEnd = bookedSlots.get(bookedSlots.size() - 1)
                .plusMinutes(APPOINTMENT_DURATION_MINUTES);
        if (lastAppointmentEnd.isBefore(range[1])) {
            gaps.add(new TimeSlotGap(lastAppointmentEnd, range[1]));
        }

        return gaps;
    }

    /**
     * Get available appointment slots for a doctor on a specific date
     * Requirements: 2.1, 2.3, 2.4
     * NEW METHOD: Returns list of available time slots that can be booked
     */
    @Transactional(readOnly = true)
    public List<LocalDateTime> getAvailableAppointmentSlots(Long doctorId, LocalDateTime date) {
        List<TimeSlotGap> gaps = findAvailableTimeSlots(doctorId, date);
        List<LocalDateTime> availableSlots = new ArrayList<>();

        // Business hours: 8 AM to 6 PM
        LocalTime businessStart = LocalTime.of(8, 0);
        LocalTime businessEnd = LocalTime.of(18, 0);

        for (TimeSlotGap gap : gaps) {
            LocalDateTime slotTime = gap.getStartTime();

            // Generate 30-minute slots within the gap and business hours
            while (slotTime.plusMinutes(APPOINTMENT_DURATION_MINUTES).isBefore(gap.getEndTime()) ||
                    slotTime.plusMinutes(APPOINTMENT_DURATION_MINUTES).isEqual(gap.getEndTime())) {

                LocalTime timeOfDay = slotTime.toLocalTime();

                // Only include slots within business hours
                if (!timeOfDay.isBefore(businessStart) &&
                        !timeOfDay.plusMinutes(APPOINTMENT_DURATION_MINUTES).isAfter(businessEnd)) {
                    availableSlots.add(slotTime);
                }

                slotTime = slotTime.plusMinutes(APPOINTMENT_DURATION_MINUTES);
            }
        }

        return availableSlots;
    }

    /**
     * Helper method to convert a single date to a date range (start and end of day)
     * UTILITY METHOD: Used by multiple methods to support repository changes
     */
    private LocalDateTime[] getDayRange(LocalDateTime targetDate) {
        LocalDateTime startOfDay = targetDate.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return new LocalDateTime[]{startOfDay, endOfDay};
    }

    /**
     * Validate appointment creation input
     */
    private void validateAppointmentCreationInput(Long patientId, Long doctorId,
                                                  LocalDateTime appointmentDateTime) {
        if (patientId == null) {
            throw new IllegalArgumentException("Patient ID is required");
        }

        if (doctorId == null) {
            throw new IllegalArgumentException("Doctor ID is required");
        }

        validateAppointmentDateTime(appointmentDateTime);
    }

    /**
     * Validate appointment date and time
     */
    private void validateAppointmentDateTime(LocalDateTime appointmentDateTime) {
        if (appointmentDateTime == null) {
            throw new IllegalArgumentException("Appointment date and time is required");
        }

        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment must be scheduled for a future date and time");
        }

        // Check if appointment is within business hours (8 AM to 6 PM)
        LocalTime appointmentTime = appointmentDateTime.toLocalTime();
        LocalTime businessStart = LocalTime.of(8, 0);
        LocalTime businessEnd = LocalTime.of(18, 0);

        if (appointmentTime.isBefore(businessStart) || appointmentTime.isAfter(businessEnd)) {
            throw new IllegalArgumentException("Appointments can only be scheduled between 8:00 AM and 6:00 PM");
        }
    }

    /**
     * Inner class to represent a time slot gap in doctor's schedule
     * Used for finding available appointment slots
     */
    public static class TimeSlotGap {
        private final LocalDateTime startTime;
        private final LocalDateTime endTime;

        public TimeSlotGap(LocalDateTime startTime, LocalDateTime endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public LocalDateTime getEndTime() {
            return endTime;
        }

        public long getDurationMinutes() {
            return java.time.Duration.between(startTime, endTime).toMinutes();
        }

        @Override
        public String toString() {
            return "TimeSlotGap{" +
                    "startTime=" + startTime +
                    ", endTime=" + endTime +
                    ", durationMinutes=" + getDurationMinutes() +
                    '}';
        }
    }
}