package server;

import com.sun.net.httpserver.HttpExchange;
import model.Patient;
import repository.AppointmentRepository;
import lesson44.Lesson44Server;

import java.net.URI;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalendarController {
    private final AppointmentRepository repository;
    private final Lesson44Server server;

    public CalendarController(AppointmentRepository repository, Lesson44Server server) {
        this.repository = repository;
        this.server = server;
    }

    public void showCalendar(HttpExchange exchange) {
        LocalDate now = LocalDate.now();
        int currentDay = now.getDayOfMonth();
        int totalDays = now.lengthOfMonth();

        LocalDate firstDayOfMonth = now.withDayOfMonth(1);
        int dayOfWeekValue = firstDayOfMonth.getDayOfWeek().getValue();
        int leadingEmptyDays = dayOfWeekValue - 1;

        Map<String, Object> data = new HashMap<>();
        data.put("currentDay", currentDay);
        data.put("totalDays", totalDays);
        data.put("leadingEmptyDays", leadingEmptyDays);

        Map<String, List<Patient>> dailyAppointments = new HashMap<>();
        for (int day = 1; day <= totalDays; day++) {
            dailyAppointments.put(String.valueOf(day), repository.findByDay(day));
        }
        data.put("dailyAppointments", dailyAppointments);

        server.renderTemplate(exchange, "calendar.ftl", data);
    }

    public void showDayDetails(HttpExchange exchange) {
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

        List<Patient> patients = repository.findByDay(day);

        Map<String, Object> data = new HashMap<>();
        data.put("day", day);
        data.put("patients", patients);

        server.renderTemplate(exchange, "day-details.ftl", data);
    }
}