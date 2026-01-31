package com.hims.omega.frontoffice.service;

import com.hims.omega.frontoffice.entity.Appointment;
import com.hims.omega.frontoffice.entity.AppointmentStatus;
import com.hims.omega.frontoffice.entity.Patient;
import com.hims.omega.frontoffice.repository.AppointmentRepository;
import com.hims.omega.frontoffice.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Transactional
public class TokenService {
    
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    
    // Thread-safe counter for token generation
    private final AtomicInteger dailyTokenCounter = new AtomicInteger(0);
    
    // Token prefix for OPD tokens
    private static final String TOKEN_PREFIX = "OPD";
    
    @Autowired
    public TokenService(AppointmentRepository appointmentRepository,
                       PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        initializeDailyCounter();
    }
    
    /**
     * Generate unique OPD token for patient arrival
     * Requirements: 3.1
     */
    public String generateOpdToken(Long patientId) {
        // Validate patient exists
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + patientId));
        
        // Check if patient already has a token for today
        Optional<Appointment> existingToken = findTodaysTokenForPatient(patientId);
        if (existingToken.isPresent()) {
            return existingToken.get().getOpdToken();
        }
        
        // Generate new unique token
        String token = generateUniqueToken();
        
        // Ensure token is unique
        while (appointmentRepository.existsByOpdToken(token)) {
            token = generateUniqueToken();
        }
        
        return token;
    }
    
    /**
     * Generate OPD token and create appointment entry for walk-in patient
     * Requirements: 3.1, 3.4
     */
    public Appointment generateTokenForWalkInPatient(Long patientId, Long doctorId, 
                                                   String consultationRoom) {
        // Generate token
        String token = generateOpdToken(patientId);
        
        // Create appointment entry for queue management
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + patientId));
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        
        // Set doctor if provided, otherwise it will be assigned later
        if (doctorId != null) {
            // Note: We would need to fetch doctor here, but for now we'll set it as null
            // and handle doctor assignment separately
        }
        
        appointment.setAppointmentDateTime(LocalDateTime.now());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setOpdToken(token);
        appointment.setConsultationRoom(consultationRoom);
        
        return appointmentRepository.save(appointment);
    }
    
    /**
     * Assign consultation room to patient with token
     * Requirements: 3.2
     */
    public Appointment assignConsultationRoom(String opdToken, String consultationRoom) {
        Appointment appointment = appointmentRepository.findByOpdToken(opdToken)
            .orElseThrow(() -> new IllegalArgumentException("No appointment found with token: " + opdToken));
        
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new IllegalStateException("Cannot assign room to appointment in status: " + 
                                          appointment.getStatus());
        }
        
        appointment.setConsultationRoom(consultationRoom);
        return appointmentRepository.save(appointment);
    }
    
    /**
     * Update patient status in the queue flow
     * Requirements: 3.3, 3.5
     */
    public Appointment updatePatientStatus(String opdToken, AppointmentStatus newStatus) {
        Appointment appointment = appointmentRepository.findByOpdToken(opdToken)
            .orElseThrow(() -> new IllegalArgumentException("No appointment found with token: " + opdToken));
        
        validateStatusTransition(appointment.getStatus(), newStatus);
        
        appointment.setStatus(newStatus);
        return appointmentRepository.save(appointment);
    }
    
    /**
     * Move patient to waiting status
     * Requirements: 3.3
     */
    public Appointment moveToWaiting(String opdToken) {
        return updatePatientStatus(opdToken, AppointmentStatus.SCHEDULED);
    }
    
    /**
     * Move patient to in-consultation status
     * Requirements: 3.3
     */
    public Appointment moveToConsultation(String opdToken) {
        return updatePatientStatus(opdToken, AppointmentStatus.IN_PROGRESS);
    }
    
    /**
     * Move patient to completed status
     * Requirements: 3.3
     */
    public Appointment moveToCompleted(String opdToken) {
        return updatePatientStatus(opdToken, AppointmentStatus.COMPLETED);
    }
    
    /**
     * Get current queue status for all patients
     * Requirements: 3.4, 3.5
     */
    @Transactional(readOnly = true)
    public List<Appointment> getCurrentQueueStatus() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        return appointmentRepository.findTodaysAppointmentsWithTokens(startOfDay,endOfDay);
    }
    
    /**
     * Get queue status for specific consultation room
     * Requirements: 3.2, 3.5
     */
    @Transactional(readOnly = true)
    public List<Appointment> getQueueStatusByRoom(String consultationRoom) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusSeconds(1);
        
        return appointmentRepository.findByConsultationRoomAndTimeRange(
            consultationRoom, startOfDay, endOfDay);
    }
    
    /**
     * Get patient position in queue
     * Requirements: 3.4
     */
    @Transactional(readOnly = true)
    public int getPatientQueuePosition(String opdToken) {
        Appointment appointment = appointmentRepository.findByOpdToken(opdToken)
            .orElseThrow(() -> new IllegalArgumentException("No appointment found with token: " + opdToken));
        
        List<Appointment> queueList = getCurrentQueueStatus();
        
        // Filter by same consultation room and status
        int position = 1;
        for (Appointment queueAppointment : queueList) {
            if (queueAppointment.getOpdToken().equals(opdToken)) {
                return position;
            }
            
            // Only count appointments that are ahead in the queue
            if (queueAppointment.getStatus() == AppointmentStatus.SCHEDULED &&
                queueAppointment.getConsultationRoom() != null &&
                queueAppointment.getConsultationRoom().equals(appointment.getConsultationRoom()) &&
                queueAppointment.getCreatedDate().isBefore(appointment.getCreatedDate())) {
                position++;
            }
        }
        
        return position;
    }
    
    /**
     * Get next patient in queue for consultation room
     * Requirements: 3.4
     */
    @Transactional(readOnly = true)
    public Optional<Appointment> getNextPatientInQueue(String consultationRoom) {
        List<Appointment> roomQueue = getQueueStatusByRoom(consultationRoom);
        
        return roomQueue.stream()
            .filter(appointment -> appointment.getStatus() == AppointmentStatus.SCHEDULED)
            .filter(appointment -> appointment.getOpdToken() != null)
            .min((a1, a2) -> a1.getCreatedDate().compareTo(a2.getCreatedDate()));
    }
    
    /**
     * Get waiting patients count for consultation room
     * Requirements: 3.5
     */
    @Transactional(readOnly = true)
    public long getWaitingPatientsCount(String consultationRoom) {
        List<Appointment> roomQueue = getQueueStatusByRoom(consultationRoom);
        
        return roomQueue.stream()
            .filter(appointment -> appointment.getStatus() == AppointmentStatus.SCHEDULED)
            .filter(appointment -> appointment.getOpdToken() != null)
            .count();
    }
    
    /**
     * Find appointment by OPD token
     * Requirements: 3.1
     */
    @Transactional(readOnly = true)
    public Optional<Appointment> findByOpdToken(String opdToken) {
        return appointmentRepository.findByOpdToken(opdToken);
    }
    
    /**
     * Check if token is valid and active
     * Requirements: 3.1
     */
    @Transactional(readOnly = true)
    public boolean isTokenValid(String opdToken) {
        Optional<Appointment> appointment = appointmentRepository.findByOpdToken(opdToken);
        
        if (appointment.isEmpty()) {
            return false;
        }
        
        // Token is valid if appointment is today and not completed/cancelled
        LocalDate appointmentDate = appointment.get().getAppointmentDateTime().toLocalDate();
        LocalDate today = LocalDate.now();
        
        return appointmentDate.equals(today) && 
               (appointment.get().getStatus() == AppointmentStatus.SCHEDULED || 
                appointment.get().getStatus() == AppointmentStatus.IN_PROGRESS);
    }
    
    /**
     * Get all active tokens for today
     * Requirements: 3.5
     */
    @Transactional(readOnly = true)
    public List<String> getTodaysActiveTokens() {
        return getCurrentQueueStatus().stream()
            .filter(appointment -> appointment.getOpdToken() != null)
            .filter(appointment -> appointment.getStatus() == AppointmentStatus.SCHEDULED || 
                                 appointment.getStatus() == AppointmentStatus.IN_PROGRESS)
            .map(Appointment::getOpdToken)
            .toList();
    }
    
    /**
     * Generate unique token string
     */
    private String generateUniqueToken() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int tokenNumber = dailyTokenCounter.incrementAndGet();
        return String.format("%s%s%03d", TOKEN_PREFIX, dateStr, tokenNumber);
    }
    
    /**
     * Initialize daily counter based on existing tokens
     */
    private void initializeDailyCounter() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        List<Appointment> todaysTokens = appointmentRepository.findTodaysAppointmentsWithTokens(startOfDay,endOfDay);
        
        int maxTokenNumber = 0;
        String todayPrefix = TOKEN_PREFIX + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        for (Appointment appointment : todaysTokens) {
            String token = appointment.getOpdToken();
            if (token != null && token.startsWith(todayPrefix)) {
                try {
                    String numberPart = token.substring(todayPrefix.length());
                    int tokenNumber = Integer.parseInt(numberPart);
                    maxTokenNumber = Math.max(maxTokenNumber, tokenNumber);
                } catch (NumberFormatException e) {
                    // Ignore malformed tokens
                }
            }
        }
        
        dailyTokenCounter.set(maxTokenNumber);
    }
    
    /**
     * Find today's token for a patient
     */
    private Optional<Appointment> findTodaysTokenForPatient(Long patientId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        List<Appointment> todaysAppointments = appointmentRepository.findTodaysAppointments(startOfDay,endOfDay);
        
        return todaysAppointments.stream()
            .filter(appointment -> appointment.getPatient().getPatientId().equals(patientId))
            .filter(appointment -> appointment.getOpdToken() != null)
            .findFirst();
    }
    
    /**
     * Validate status transition for patient flow
     */
    private void validateStatusTransition(AppointmentStatus currentStatus, AppointmentStatus newStatus) {
        if (currentStatus == newStatus) {
            return; // No change needed
        }
        
        switch (currentStatus) {
            case SCHEDULED:
                if (newStatus != AppointmentStatus.IN_PROGRESS && 
                    newStatus != AppointmentStatus.CANCELLED) {
                    throw new IllegalStateException(
                        "Cannot transition from SCHEDULED to " + newStatus);
                }
                break;
                
            case IN_PROGRESS:
                if (newStatus != AppointmentStatus.COMPLETED && 
                    newStatus != AppointmentStatus.CANCELLED) {
                    throw new IllegalStateException(
                        "Cannot transition from IN_PROGRESS to " + newStatus);
                }
                break;
                
            case COMPLETED:
            case CANCELLED:
                throw new IllegalStateException(
                    "Cannot change status from " + currentStatus);
                
            default:
                throw new IllegalStateException("Unknown status: " + currentStatus);
        }
    }
}