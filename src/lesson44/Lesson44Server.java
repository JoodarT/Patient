package lesson44;

import com.sun.net.httpserver.HttpExchange;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import repository.AppointmentRepository;
import server.BasicServer;
import server.ContentType;
import server.ResponseCodes;
import server.CalendarController;
import server.BookingController;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Map;

public class Lesson44Server extends BasicServer {
    private final Configuration freemarker;
    private final CalendarController calendarController;
    private final BookingController bookingController;

    public Lesson44Server(String host, int port) throws IOException {
        super(host, port);
        this.freemarker = initFreeMarker();
        AppointmentRepository repository = new AppointmentRepository();
        this.calendarController = new CalendarController(repository, this);
        this.bookingController = new BookingController(repository, this);
        registerRoutes();
    }

    private Configuration initFreeMarker() {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_29);
        try {
            cfg.setDirectoryForTemplateLoading(new File("data"));
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.HTML_DEBUG_HANDLER);
            cfg.setLogTemplateExceptions(false);
            cfg.setWrapUncheckedExceptions(true);
            cfg.setFallbackOnNullLoopVariable(false);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return cfg;
    }

    private void registerRoutes() {
        registerGet("/calendar", calendarController::showCalendar);
        registerGet("/day", calendarController::showDayDetails);
        registerGet("/book", bookingController::showBookForm);
        registerGet("/move", bookingController::showMoveForm);
        getRoutes().put("POST /delete", bookingController::deleteAppointment);
        getRoutes().put("POST /book", bookingController::createAppointment);
        getRoutes().put("POST /move", bookingController::postMoveAppointment);
    }
    public void renderTemplate(HttpExchange exchange, String templateFile, Map<String, Object> data) {
        try {
            Template template = freemarker.getTemplate(templateFile);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (OutputStreamWriter writer = new OutputStreamWriter(out, "UTF-8")) {
                template.process(data, writer);
                writer.flush();
            }
            byte[] bytes = out.toByteArray();
            sendByteData(exchange, ResponseCodes.OK, ContentType.TEXT_HTML, bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}