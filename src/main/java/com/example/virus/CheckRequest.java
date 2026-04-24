package com.example.virus;

public class CheckRequest {
    private String name;
    private int feverDays;
    private int coughDays;
    private int fatigueDays;
    private int soreThroatDays;
    private int runnyNoseDays;
    private int dyspneaDays;
    private boolean hasChronicDisease;
    private String ageGroup;
    private boolean closeContact;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getFeverDays() {
        return feverDays;
    }

    public void setFeverDays(int feverDays) {
        this.feverDays = feverDays;
    }

    public int getCoughDays() {
        return coughDays;
    }

    public void setCoughDays(int coughDays) {
        this.coughDays = coughDays;
    }

    public int getFatigueDays() {
        return fatigueDays;
    }

    public void setFatigueDays(int fatigueDays) {
        this.fatigueDays = fatigueDays;
    }

    public int getSoreThroatDays() {
        return soreThroatDays;
    }

    public void setSoreThroatDays(int soreThroatDays) {
        this.soreThroatDays = soreThroatDays;
    }

    public int getRunnyNoseDays() {
        return runnyNoseDays;
    }

    public void setRunnyNoseDays(int runnyNoseDays) {
        this.runnyNoseDays = runnyNoseDays;
    }

    public int getDyspneaDays() {
        return dyspneaDays;
    }

    public void setDyspneaDays(int dyspneaDays) {
        this.dyspneaDays = dyspneaDays;
    }

    public boolean isHasChronicDisease() {
        return hasChronicDisease;
    }

    public void setHasChronicDisease(boolean hasChronicDisease) {
        this.hasChronicDisease = hasChronicDisease;
    }

    public String getAgeGroup() {
        return ageGroup;
    }

    public void setAgeGroup(String ageGroup) {
        this.ageGroup = ageGroup;
    }

    public boolean isCloseContact() {
        return closeContact;
    }

    public void setCloseContact(boolean closeContact) {
        this.closeContact = closeContact;
    }
}
