package com.hims.omega.frontoffice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;
    
    @NotBlank(message = "Staff ID is required")
    @Size(max = 50, message = "Staff ID must not exceed 50 characters")
    @Column(name = "staff_id", nullable = false, length = 50)
    private String staffId;
    
    @NotBlank(message = "Action is required")
    @Size(max = 100, message = "Action must not exceed 100 characters")
    @Column(name = "action", nullable = false, length = 100)
    private String action;
    
    @NotBlank(message = "Entity type is required")
    @Size(max = 50, message = "Entity type must not exceed 50 characters")
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;
    
    @NotBlank(message = "Entity ID is required")
    @Size(max = 50, message = "Entity ID must not exceed 50 characters")
    @Column(name = "entity_id", nullable = false, length = 50)
    private String entityId;
    
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;
    
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;
    
    @NotNull(message = "Timestamp is required")
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Size(max = 255, message = "Description must not exceed 255 characters")
    @Column(name = "description")
    private String description;
    
    @Size(max = 45, message = "IP address must not exceed 45 characters")
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    @Size(max = 255, message = "User agent must not exceed 255 characters")
    @Column(name = "user_agent")
    private String userAgent;
    
    // Static ObjectMapper for JSON serialization
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // Constructors
    public AuditLog() {
        this.timestamp = LocalDateTime.now();
    }
    
    public AuditLog(String staffId, String action, String entityType, String entityId) {
        this();
        this.staffId = staffId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
    }
    
    public AuditLog(String staffId, String action, String entityType, String entityId, 
                   Object oldValue, Object newValue) {
        this(staffId, action, entityType, entityId);
        setOldValueFromObject(oldValue);
        setNewValueFromObject(newValue);
    }
    
    // Audit entry creation methods
    public static AuditLog createEntry(String staffId, String action, String entityType, 
                                     String entityId, String description) {
        AuditLog auditLog = new AuditLog(staffId, action, entityType, entityId);
        auditLog.setDescription(description);
        return auditLog;
    }
    
    public static AuditLog createCreateEntry(String staffId, String entityType, 
                                           String entityId, Object newValue) {
        AuditLog auditLog = new AuditLog(staffId, "CREATE", entityType, entityId);
        auditLog.setNewValueFromObject(newValue);
        auditLog.setDescription("Entity created");
        return auditLog;
    }
    
    public static AuditLog createUpdateEntry(String staffId, String entityType, 
                                           String entityId, Object oldValue, Object newValue) {
        AuditLog auditLog = new AuditLog(staffId, "UPDATE", entityType, entityId);
        auditLog.setOldValueFromObject(oldValue);
        auditLog.setNewValueFromObject(newValue);
        auditLog.setDescription("Entity updated");
        return auditLog;
    }
    
    public static AuditLog createDeleteEntry(String staffId, String entityType, 
                                           String entityId, Object oldValue) {
        AuditLog auditLog = new AuditLog(staffId, "DELETE", entityType, entityId);
        auditLog.setOldValueFromObject(oldValue);
        auditLog.setDescription("Entity deleted");
        return auditLog;
    }
    
    public static AuditLog createLoginEntry(String staffId, String ipAddress, String userAgent) {
        AuditLog auditLog = new AuditLog(staffId, "LOGIN", "USER", staffId);
        auditLog.setIpAddress(ipAddress);
        auditLog.setUserAgent(userAgent);
        auditLog.setDescription("User logged in");
        return auditLog;
    }
    
    public static AuditLog createLogoutEntry(String staffId, String ipAddress) {
        AuditLog auditLog = new AuditLog(staffId, "LOGOUT", "USER", staffId);
        auditLog.setIpAddress(ipAddress);
        auditLog.setDescription("User logged out");
        return auditLog;
    }
    
    // JSON serialization helper methods
    public void setOldValueFromObject(Object object) {
        this.oldValue = serializeToJson(object);
    }
    
    public void setNewValueFromObject(Object object) {
        this.newValue = serializeToJson(object);
    }
    
    private String serializeToJson(Object object) {
        if (object == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            // Fallback to toString if JSON serialization fails
            return object.toString();
        }
    }
    
    public <T> T deserializeOldValue(Class<T> clazz) {
        return deserializeFromJson(this.oldValue, clazz);
    }
    
    public <T> T deserializeNewValue(Class<T> clazz) {
        return deserializeFromJson(this.newValue, clazz);
    }
    
    private <T> T deserializeFromJson(String json, Class<T> clazz) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            // Return null if deserialization fails
            return null;
        }
    }
    
    // Utility methods
    public boolean isCreateAction() {
        return "CREATE".equalsIgnoreCase(this.action);
    }
    
    public boolean isUpdateAction() {
        return "UPDATE".equalsIgnoreCase(this.action);
    }
    
    public boolean isDeleteAction() {
        return "DELETE".equalsIgnoreCase(this.action);
    }
    
    public boolean isLoginAction() {
        return "LOGIN".equalsIgnoreCase(this.action);
    }
    
    public boolean isLogoutAction() {
        return "LOGOUT".equalsIgnoreCase(this.action);
    }
    
    // Getters and Setters
    public Long getAuditId() {
        return auditId;
    }
    
    public void setAuditId(Long auditId) {
        this.auditId = auditId;
    }
    
    public String getStaffId() {
        return staffId;
    }
    
    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    
    public String getOldValue() {
        return oldValue;
    }
    
    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }
    
    public String getNewValue() {
        return newValue;
    }
    
    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AuditLog auditLog = (AuditLog) o;
        return Objects.equals(auditId, auditLog.auditId) &&
               Objects.equals(staffId, auditLog.staffId) &&
               Objects.equals(action, auditLog.action) &&
               Objects.equals(entityType, auditLog.entityType) &&
               Objects.equals(entityId, auditLog.entityId) &&
               Objects.equals(timestamp, auditLog.timestamp);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(auditId, staffId, action, entityType, entityId, timestamp);
    }
    
    @Override
    public String toString() {
        return "AuditLog{" +
                "auditId=" + auditId +
                ", staffId='" + staffId + '\'' +
                ", action='" + action + '\'' +
                ", entityType='" + entityType + '\'' +
                ", entityId='" + entityId + '\'' +
                ", timestamp=" + timestamp +
                ", description='" + description + '\'' +
                '}';
    }
}