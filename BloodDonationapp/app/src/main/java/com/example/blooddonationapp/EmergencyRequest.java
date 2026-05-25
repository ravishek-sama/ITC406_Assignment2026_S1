package com.example.blooddonationapp;

public class EmergencyRequest {
    private String requestId;
    private String hospitalName;
    private String bloodType;
    private String details;
    private String emergencyContact;
    private long timestamp;
    private String status;

    public EmergencyRequest() {
    }

    public EmergencyRequest(String requestId, String hospitalName, String bloodType, String details, 
                            String emergencyContact, long timestamp, String status) {
        this.requestId = requestId;
        this.hospitalName = hospitalName;
        this.bloodType = bloodType;
        this.details = details;
        this.emergencyContact = emergencyContact;
        this.timestamp = timestamp;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
