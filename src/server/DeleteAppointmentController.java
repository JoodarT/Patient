package server;

import com.sun.net.httpserver.HttpExchange;
import lesson44.Lesson44Server;
import repository.AppointmentRepository;

import java.time.LocalDate;
import java.util.Map;

public class DeleteAppointmentController extends BaseController {

    public DeleteAppointmentController(AppointmentRepository repository, Lesson44Server server) {
        super(repository, server);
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
}