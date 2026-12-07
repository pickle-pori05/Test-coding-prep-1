import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

// Start the app here (Run ▶). Then open http://localhost:8080
// This class is like a CONTROLLER: each route reads the input, calls BookingService, returns JSON.
// All booking rules stay in BookingService.
public class BookingApplication {
    private static final BookingService service = new BookingService();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Screen: page.html, page.css, page.js from the web/ folder
        server.createContext("/", HttpHelper::sendStaticFile);

        // API 1: book a room
        server.createContext("/api/book", ex -> {
            Map<String, String> p = HttpHelper.readParams(ex);
            try {
                service.book(p.get("room"), p.get("person"),
                        LocalDate.parse(p.get("date")),
                        LocalTime.parse(p.get("start")),
                        LocalTime.parse(p.get("end")));
                HttpHelper.sendJson(ex, "{\"ok\":true}");
            } catch (IllegalArgumentException e) {          // our rules: overlap, unknown room...
                HttpHelper.sendJson(ex, "{\"ok\":false,\"error\":\"" + e.getMessage() + "\"}");
            } catch (Exception e) {                          // empty or wrong date/time
                HttpHelper.sendJson(ex, "{\"ok\":false,\"error\":\"Please fill in all fields.\"}");
            }
        });

        // API 2: list bookings of one room on one day
        server.createContext("/api/list", ex -> {
            Map<String, String> p = HttpHelper.readParams(ex);
            List<Booking> bookings = service.list(p.get("room"), LocalDate.parse(p.get("date")));
            HttpHelper.sendJson(ex, toJson(bookings));
        });

        // API 3: cancel a booking
        server.createContext("/api/cancel", ex -> {
            Map<String, String> p = HttpHelper.readParams(ex);
            boolean ok = service.cancel(Integer.parseInt(p.get("id")));
            HttpHelper.sendJson(ex, "{\"ok\":" + ok + "}");
        });

        server.start();
        System.out.println("Open http://localhost:8080 in your browser");
    }

    // Turn a list of bookings into JSON: [{"id":1,"person":"Misato","start":"10:00","end":"11:00"}, ...]
    private static String toJson(List<Booking> bookings) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (i > 0) json.append(",");
            json.append("{\"id\":").append(b.getId())
                .append(",\"person\":\"").append(HttpHelper.escape(b.getPerson()))
                .append("\",\"start\":\"").append(b.getStart())
                .append("\",\"end\":\"").append(b.getEnd())
                .append("\"}");
        }
        return json.append("]").toString();
    }
}