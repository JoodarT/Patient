package model;

public enum PatientType {
    PRIMARY("Первичный"),
    SECONDARY("Вторичный");

    private final String title;

    PatientType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
