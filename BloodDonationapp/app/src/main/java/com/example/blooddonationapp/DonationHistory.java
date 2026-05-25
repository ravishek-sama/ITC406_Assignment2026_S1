package com.example.blooddonationapp;

public class DonationHistory {
    private String historyId;
    private String donorId;
    private String hospitalName;
    private long date;
    private int units;

    public DonationHistory() {
    }

    public DonationHistory(String historyId, String donorId, String hospitalName, long date, int units) {
        this.historyId = historyId;
        this.donorId = donorId;
        this.hospitalName = hospitalName;
        this.date = date;
        this.units = units;
    }

    public String getHistoryId() { return historyId; }
    public void setHistoryId(String historyId) { this.historyId = historyId; }

    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public int getUnits() { return units; }
    public void setUnits(int units) { this.units = units; }
}
