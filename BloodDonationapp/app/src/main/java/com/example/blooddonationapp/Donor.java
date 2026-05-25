package com.example.blooddonationapp;

public class Donor {
    private String donorId;
    private String fullName;
    private int age;
    private String gender;
    private String bloodType;
    private String phone;
    private String email;

    public Donor() {
    }

    public Donor(String donorId, String fullName, int age, String gender, String bloodType, 
                 String phone, String email) {
        this.donorId = donorId;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.bloodType = bloodType;
        this.phone = phone;
        this.email = email;
    }

    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
