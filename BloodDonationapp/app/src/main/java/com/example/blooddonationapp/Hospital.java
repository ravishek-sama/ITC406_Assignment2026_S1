package com.example.blooddonationapp;

public class Hospital {
    private String hospitalId;
    private String name;
    private String address;
    private String contact;
    private String locationDetails;

    public Hospital() {
    }

    public Hospital(String hospitalId, String name, String address, String contact, String locationDetails) {
        this.hospitalId = hospitalId;
        this.name = name;
        this.address = address;
        this.contact = contact;
        this.locationDetails = locationDetails;
    }

    public String getHospitalId() { return hospitalId; }
    public void setHospitalId(String hospitalId) { this.hospitalId = hospitalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getLocationDetails() { return locationDetails; }
    public void setLocationDetails(String locationDetails) { this.locationDetails = locationDetails; }
}
