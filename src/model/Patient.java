package model;

public class Patient {
    private String id;
    private String time;
    private String fullName;
    private String birthDate;
    private PatientType type;
    private String symptoms;
    private int dayOfMonth;

    public Patient() {
    }

    public Patient(String id, String time, String fullName, String birthDate, PatientType type, String symptoms, int dayOfMonth) {
        this.id = id;
        this.time = time;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.type = type;
        this.symptoms = symptoms;
        this.dayOfMonth = dayOfMonth;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public PatientType getType() {
        return type;
    }

    public void setType(PatientType type) {
        this.type = type;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public int getDayOfMonth() {
        return dayOfMonth;
    }

    public void setDayOfMonth(int dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }
}