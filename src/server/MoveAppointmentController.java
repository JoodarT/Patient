package server;

import com.sun.net.httpserver.HttpExchange;
import lesson44.Lesson44Server;
import model.Patient;
import repository.AppointmentRepository;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

public class MoveAppointmentController extends BaseController {

    public MoveAppointmentController(AppointmentRepository repository, Lesson44Server server) {
        super(repository, server);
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

        if (oldDay != newDay && repository.findByDay(newDay).size() >= 9) {
            sendError(exchange, 400, "Ошибка: На выбранный день уже записано максимальное количество пациентов (9 человек)!");
            return;
        }

        boolean isTimeBusy = repository.findByDay(newDay).stream()
                .anyMatch(p -> !p.getId().equals(id) && p.getTime().equals(newTime));
        if (isTimeBusy) {
            sendError(exchange, 400, "Ошибка: Выбранное время на этот день уже занято другим пациентом!");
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
}