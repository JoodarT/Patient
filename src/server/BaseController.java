package server;

import com.sun.net.httpserver.HttpExchange;
import lesson44.Lesson44Server;
import repository.AppointmentRepository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public abstract class BaseController {
    protected final AppointmentRepository repository;
    protected final Lesson44Server server;

    public BaseController(AppointmentRepository repository, Lesson44Server server) {
        this.repository = repository;
        this.server = server;
    }

    protected Map<String, String> parseBody(HttpExchange exchange) {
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

    protected void redirect(HttpExchange exchange, String location) {
        try {
            exchange.getResponseHeaders().set("Location", location);
            exchange.sendResponseHeaders(303, -1);
            exchange.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected void sendError(HttpExchange exchange, int status, String message) {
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