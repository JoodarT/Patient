package server;

import com.sun.net.httpserver.HttpExchange;
import lesson44.Lesson44Server;
import model.Patient;
import model.PatientType;
import repository.AppointmentRepository;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CreateAppointmentController extends BaseController {

    public CreateAppointmentController(AppointmentRepository repository, Lesson44Server server) {
        super(repository, server);
    }

    public void showBookForm(HttpExchange exchange) {
        URI uri = exchange.getRequestURI();
        String query = uri.getQuery();
        int day = LocalDate.now().getDayOfMonth();

        if (query != null && query.contains("date=")) {
            try {
                String dayStr = query.split("date=")[1].split("&")[0];
                day = Integer.parseInt(dayStr);
            } catch (Exception e) {
                day = LocalDate.now().getDayOfMonth();
            }
        }

        LocalDate now = LocalDate.now();
        if (day < now.getDayOfMonth()) {
            sendError(exchange, 400, "Нельзя записывать пациентов на прошедшие дни!");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("day", day);
        data.put("types", PatientType.values());

        server.renderTemplate(exchange, "book.ftl", data);
    }

    public void createAppointment(HttpExchange exchange) {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        Map<String, String> params = parseBody(exchange);
        int day = Integer.parseInt(params.get("day"));

        LocalDate now = LocalDate.now();
        if (day < now.getDayOfMonth()) {
            sendError(exchange, 400, "Нельзя записывать пациентов на прошедшие дни!");
            return;
        }

        if (repository.findByDay(day).size() >= 9) {
            sendError(exchange, 400, "Ошибка: На этот день уже записано максимальное количество пациентов (9 человек)!");
            return;
        }

        String id = UUID.randomUUID().toString();
        String fullName = params.get("fullName");
        String birthDate = params.get("birthDate");
        String time = params.get("time");
        PatientType type = PatientType.valueOf(params.get("type"));
        String symptoms = params.get("symptoms");

        boolean isTimeBusy = repository.findByDay(day).stream()
                .anyMatch(p -> p.getTime().equals(time));
        if (isTimeBusy) {
            sendError(exchange, 400, "Ошибка: Это время уже занято другим пациентом!");
            return;
        }

        if (birthDate == null || !birthDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            sendError(exchange, 400, "Ошибка: Дата рождения должна быть заполнена полностью в формате ГГГГ-ММ-ДД!");
            return;
        }

        try {
            LocalDate bDate = LocalDate.parse(birthDate);
            if (bDate.isAfter(now)) {
                sendError(exchange, 400, "Ошибка: Дата рождения не может быть в будущем!");
                return;
            }
            if (bDate.isBefore(now.minusYears(90))) {
                sendError(exchange, 400, "Ошибка: Возраст пациента не должен превышать 90 лет!");
                return;
            }
        } catch (Exception e) {
            sendError(exchange, 400, "Ошибка: Некорректная дата рождения!");
            return;
        }

        try {
            LocalTime appointmentTime = LocalTime.parse(time);
            LocalTime startTime = LocalTime.of(7, 0);
            LocalTime endTime = LocalTime.of(19, 0);
            if (appointmentTime.isBefore(startTime) || appointmentTime.isAfter(endTime)) {
                sendError(exchange, 400, "Ошибка: Время записи должно быть в диапазоне от 07:00 до 19:00!");
                return;
            }
        } catch (Exception e) {
            sendError(exchange, 400, "Ошибка: Некорректный формат времени!");
            return;
        }

        if (type == PatientType.SECONDARY) {
            boolean hasHistory = repository.findAll().stream()
                    .anyMatch(p -> p.getFullName().equalsIgnoreCase(fullName));
            if (!hasHistory) {
                sendError(exchange, 400, "Ошибка: Вторичный прием возможен только для пациентов, которые уже были записаны ранее!");
                return;
            }
        }

        Patient patient = new Patient(id, time, fullName, birthDate, type, symptoms, day);
        repository.addPatient(patient);

        redirect(exchange, "/day?date=" + day);
    }
}