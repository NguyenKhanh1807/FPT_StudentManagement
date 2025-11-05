package org.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

public class StudentApiServer {

    private final StudentRepository repo = new StudentRepository();
    private HttpServer server;

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        // API routes
        server.createContext("/api/students", new StudentsHandler());
        // Static (index.html under /public)
        server.createContext("/", new StaticHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("Server started at http://localhost:" + port);
    }

    class StudentsHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            URI uri = ex.getRequestURI();
            String path = uri.getPath(); // /api/students or /api/students/{id}
            try {
                if ("POST".equalsIgnoreCase(method) && "/api/students".equals(path)) {
                    String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    Map<String,String> obj = JsonUtil.parseObject(body);
                    Student s = new Student(
                            obj.get("id"),
                            obj.get("name"),
                            parseInt(obj.get("yearOfBirth")),
                            obj.get("major")
                    );
                    Student created = repo.insert(s);
                    respondJson(ex, 200, JsonUtil.toJson(Map.of(
                            "id", created.getId(),
                            "name", created.getName(),
                            "yearOfBirth", created.getYearOfBirth(),
                            "major", created.getMajor()
                    )));
                    return;
                }
                if ("PUT".equalsIgnoreCase(method) && path.startsWith("/api/students/")) {
                    String id = path.substring("/api/students/".length());
                    String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    Map<String,String> obj = JsonUtil.parseObject(body);
                    String newName = obj.get("name");
                    Integer newYear = obj.get("yearOfBirth") == null ? null : parseInt(obj.get("yearOfBirth"));
                    Optional<Student> updated = repo.update(id, newName, newYear);
                    if (updated.isEmpty()) {
                        respondJson(ex, 404, JsonUtil.toJson(Map.of("error","Not Found")));
                        return;
                    }
                    Student s = updated.get();
                    respondJson(ex, 200, JsonUtil.toJson(Map.of(
                            "id", s.getId(),
                            "name", s.getName(),
                            "yearOfBirth", s.getYearOfBirth(),
                            "major", s.getMajor()
                    )));
                    return;
                }
                respondJson(ex, 405, JsonUtil.toJson(Map.of("error","Method/Path not allowed")));
            } catch (IllegalArgumentException iae) {
                respondJson(ex, 400, JsonUtil.toJson(Map.of("error", iae.getMessage())));
            } catch (Exception e) {
                respondJson(ex, 500, JsonUtil.toJson(Map.of("error","Internal error: "+e.getMessage())));
            }
        }
    }

    class StaticHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            if ("/".equals(path)) path = "/index.html";
            String resource = "/public" + path; // classpath
            InputStream in = StudentApiServer.class.getResourceAsStream(resource);
            if (in == null) {
                respond(ex, 404, "Not Found");
                return;
            }
            byte[] bytes = in.readAllBytes();
            String ct = contentType(path);
            ex.getResponseHeaders().add("Content-Type", ct);
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        }
    }

    private static int parseInt(String s) {
        if (s == null) throw new IllegalArgumentException("yearOfBirth là bắt buộc");
        return Integer.parseInt(s.trim());
    }
    private static String contentType(String p) {
        if (p.endsWith(".html")) return "text/html; charset=utf-8";
        if (p.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (p.endsWith(".css")) return "text/css; charset=utf-8";
        return "text/plain; charset=utf-8";
    }
    private static void respond(HttpExchange ex, int code, String text) throws IOException {
        byte[] b = text.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }
    private static void respondJson(HttpExchange ex, int code, String json) throws IOException {
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        respond(ex, code, json);
    }
}