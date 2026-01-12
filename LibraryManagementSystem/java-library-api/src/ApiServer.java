import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ApiServer {

    public static void main(String[] args) throws Exception {

       HttpServer server = HttpServer.create(new InetSocketAddress(9090), 0);
        ObjectMapper mapper = new ObjectMapper();

        server.createContext("/books", exchange -> {

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().add("Content-Type", "application/json");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                String method = exchange.getRequestMethod();
                String path = exchange.getRequestURI().getPath();

                // ---------- ADD BOOK ----------
                if ("POST".equals(method) && path.equals("/books")) {
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    LibraryDAO.addBook(body);
                    send(exchange, 201, "{\"message\":\"Book added\"}");
                }

                // ---------- GET BOOKS ----------
                else if ("GET".equals(method) && path.equals("/books")) {
                    List<String> books = LibraryDAO.getAllBooks();
                    send(exchange, 200, "[" + String.join(",", books) + "]");
                }

                // ---------- UPDATE BOOK ----------
                else if ("PUT".equals(method) && path.startsWith("/books/")) {
                    int id = Integer.parseInt(path.substring("/books/".length()));
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    LibraryDAO.updateBook(id, body);
                    send(exchange, 200, "{\"message\":\"Book updated\"}");
                }

                // ---------- DELETE BOOK ----------
                else if ("DELETE".equals(method) && path.startsWith("/books/")) {
                    int id = Integer.parseInt(path.substring("/books/".length()));
                    LibraryDAO.deleteBook(id);
                    send(exchange, 200, "{\"message\":\"Book deleted\"}");
                }

                else {
                    send(exchange, 404, "{\"error\":\"Endpoint not found\"}");
                }

            } catch (Exception e) {
                send(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        });

        server.start();
        System.out.println("Library API running at http://localhost:9090");
    }

    private static void send(HttpExchange exchange, int code, String body) {
        try {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(code, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        } catch (Exception ignored) {}
    }
}
