package repository;

import model.Patient;
import model.PatientType;
import server.Generator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

public class AppointmentRepository {
    private final List<Patient> appointments = new ArrayList<>();

    public AppointmentRepository() {
        generateInitialData();
    }

    private void generateInitialData() {
        Random random = new Random();
        String[] timeSlots = {"08:00", "09:30", "11:00", "13:00", "14:30", "16:00"};

        for (int day = 1; day <= 31; day++) {
            int patientsCount = random.nextInt(4) + 1;

            for (int i = 0; i < patientsCount; i++) {
                String id = UUID.randomUUID().toString();
                String time = timeSlots[random.nextInt(timeSlots.length)];
                String fullName = Generator.makeName();
                String birthDate = (random.nextInt(30) + 1970) + "-05-15";
                PatientType type = random.nextBoolean() ? PatientType.PRIMARY : PatientType.SECONDARY;
                String symptoms = Generator.makeDescription();

                appointments.add(new Patient(id, time, fullName, birthDate, type, symptoms, day));
            }
        }
    }

    public List<Patient> findAll() {
        return new ArrayList<>(appointments);
    }

    public List<Patient> findByDay(int day) {
        return appointments.stream()
                .filter(p -> p.getDayOfMonth() == day)
                .sorted((p1, p2) -> p1.getTime().compareTo(p2.getTime()))
                .collect(Collectors.toList());
    }

    public void addPatient(Patient patient) {
        appointments.add(patient);
    }

    public boolean deletePatient(String id) {
        return appointments.removeIf(p -> p.getId().equals(id));
    }
}