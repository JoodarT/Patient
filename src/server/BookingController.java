package server;

import com.sun.net.httpserver.HttpExchange;
import model.Patient;
import model.PatientType;
import repository.AppointmentRepository;
import lesson44.Lesson44Server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BookingController {
    private final AppointmentRepository repository;
    private final Lesson44Server server;

    public BookingController(AppointmentRepository repository, Lesson44Server server) {
        this.repository = repository;
        this.server = server;
    }

    public void showMoveForm(HttpExchange exchange) {
        URI uri = exchange.getRequestURI();
        String query = uri.getQuery();
        String id = null;

        if (query != null && query.contains("id=")) {
            id = query.split("id=")[1].split("&")[0];
        }

        if (id == null) {
            sendError(exchange, 400, "Ошибка: Не указан ID записи!");
            return;
        }

        String finalId = id;
        Patient patient = repository.findAll().stream()
                .filter(p -> p.getId().equals(finalId))
                .findFirst()
                .orElse(null);

        if (patient == null) {
            sendError(exchange, 404, "Запись не найдена!");
            return;
        }

        LocalDate now = LocalDate.now();
        if (patient.getDayOfMonth() < now.getDayOfMonth()) {
            sendError(exchange, 400, "Ошибка: Нельзя изменять или переносить записи за прошедшие дни!");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("patient", patient);

        server.renderTemplate(exchange, "move.ftl", data);
    }

    public void postMoveAppointment(HttpExchange exchange) {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        Map<String, String> params = parseBody(exchange);
        String id = params.get("id");
        int oldDay = Integer.parseInt(params.get("oldDay"));
        int newDay = Integer.parseInt(params.get("day"));
        String newTime = params.get("time");

        LocalDate now = LocalDate.now();
        int currentDay = now.getDayOfMonth();

        if (oldDay < currentDay) {
            sendError(exchange, 400, "Ошибка: Исходная запись уже в прошлом, её нельзя перенести!");
            return;
        }

        if (newDay <= currentDay) {
            sendError(exchange, 400, "Ошибка: Перенос возможен только на будущие дни!");
            return;
        }

        try {
            LocalTime appointmentTime = LocalTime.parse(newTime);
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

        Patient oldPatient = repository.findAll().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (oldPatient != null) {
            repository.deletePatient(id);
            Patient updatedPatient = new Patient(
                    oldPatient.getId(),
                    newTime,
                    oldPatient.getFullName(),
                    oldPatient.getBirthDate(),
                    oldPatient.getType(),
                    oldPatient.getSymptoms(),
                    newDay
            );
            repository.addPatient(updatedPatient);
        }

        redirect(exchange, "/day?date=" + newDay);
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

    public void deleteAppointment(HttpExchange exchange) {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        Map<String, String> params = parseBody(exchange);
        String id = params.get("id");
        String dayStr = params.get("day");

        if (dayStr != null) {
            try {
                int day = Integer.parseInt(dayStr);
                LocalDate now = LocalDate.now();
                if (day < now.getDayOfMonth()) {
                    sendError(exchange, 400, "Ошибка: Нельзя удалять записи за прошедшие дни!");
                    return;
                }
            } catch (NumberFormatException e) {
                sendError(exchange, 400, "Ошибка: Некорректный формат дня!");
                return;
            }
        }

        if (id != null) {
            repository.deletePatient(id);
        }

        redirect(exchange, "/day?date=" + (dayStr != null ? dayStr : "1"));
    }

    private Map<String, String> parseBody(HttpExchange exchange) {
        Map<String, String> result = new HashMap<>();
        try {
            InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            String body = sb.toString();
            if (!body.isBlank()) {
                String[] pairs = body.split("&");
                for (String pair : pairs) {
                    String[] kv = pair.split("=");
                    if (kv.length == 2) {
                        String key = java.net.URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                        String value = java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                        result.put(key, value);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    private void redirect(HttpExchange exchange, String location) {
        try {
            exchange.getResponseHeaders().set("Location", location);
            exchange.sendResponseHeaders(303, -1);
            exchange.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendError(HttpExchange exchange, int status, String message) {
        try {
            byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}