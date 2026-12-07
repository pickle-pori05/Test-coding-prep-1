import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// A tiny local web server: http://localhost:8080
// The screen (web/index.html) only CALLS BookingService. All rules stay in the service.
public class WebServer {
    private static final BookingService service = new BookingService();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", WebServer::handlePage);
        server.createContext("/api/book", WebServer::handleBook);
        server.createContext("/api/list", WebServer::handleList);
        server.createContext("/api/cancel", WebServer::handleCancel);
        server.start();
        System.out.println("Open http://localhost:8080 in your browser");
    }

    // GET / → send the HTML page
    private static void handlePage(HttpExchange ex) throws IOException {
        Path page = Path.of("web", "index.html");
        if (!Files.exists(page)) {
            send(ex, 404, "text/plain", "index.html not found at " + page.toAbsolutePath());
            return;
        }
        send(ex, 200, "text/html", Files.readString(page));
    }

    // POST /api/book (room, person, date, start, end) → {"ok":true} or {"ok":false,"error":"..."}
    private static void handleBook(HttpExchange ex) throws IOException {
        Map<String, String> p = readForm(ex);
        try {
            service.book(p.get("room"), p.get("person"),
                    LocalDate.parse(p.get("date")),
                    LocalTime.parse(p.get("start")), LocalTime.parse(p.get("end")));
            send(ex, 200, "application/json", "{\"ok\":true}");
        } catch (IllegalArgumentException e) {
            // our own validation errors (unknown room, overlap, ...)
            send(ex, 200, "application/json", "{\"ok\":false,\"error\":\"" + esc(e.getMessage()) + "\"}");
        } catch (Exception e) {
            // missing or badly formatted date/time
            send(ex, 200, "application/json", "{\"ok\":false,\"error\":\"Please fill in all fields.\"}");
        }
    }

    // GET /api/list?room=01&date=2027-02-10 → JSON array of bookings
    private static void handleList(HttpExchange ex) throws IOException {
        Map<String, String> q = parse(ex.getRequestURI().getRawQuery());
        StringBuilder json = new StringBuilder("[");
        try {
            List<Booking> list = service.list(q.get("room"), LocalDate.parse(q.get("date")));
            for (int i = 0; i < list.size(); i++) {
                Booking b = list.get(i);
                if (i > 0) json.append(",");
                json.append("{\"id\":").append(b.getId())
                    .append(",\"room\":\"").append(b.getRoom().getName())
                    .append("\",\"person\":\"").append(esc(b.getPerson()))
                    .append("\",\"start\":\"").append(b.getStart())
                    .append("\",\"end\":\"").append(b.getEnd()).append("\"}");
            }
        } catch (Exception e) {
            // no date yet → empty list
        }
        send(ex, 200, "application/json", json.append("]").toString());
    }

    // POST /api/cancel (id) → {"ok":true/false}
    private static void handleCancel(HttpExchange ex) throws IOException {
        Map<String, String> p = readForm(ex);
        boolean ok = false;
        try {
            ok = service.cancel(Integer.parseInt(p.get("id")));
        } catch (NumberFormatException e) {
            // bad id → ok stays false
        }
        send(ex, 200, "application/json", "{\"ok\":" + ok + "}");
    }

    // ---------- small helpers ----------
    private static Map<String, String> readForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parse(body);
    }

    private static Map<String, String> parse(String text) {
        Map<String, String> map = new HashMap<>();
        if (text == null || text.isEmpty()) return map;
        for (String pair : text.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}