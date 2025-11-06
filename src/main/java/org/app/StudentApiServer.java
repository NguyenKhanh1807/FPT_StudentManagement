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
import java.net.URLDecoder;
import java.util.stream.Collectors;
import java.util.List;
import java.util.HashMap;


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
                // ======= SEARCH (GET) =======
                // GET /api/students?id=S001  → trả 1 record
                // GET /api/students?name=an  → trả { "names": ["An","An Nguyen", ...] }
                if ("GET".equalsIgnoreCase(method) && path.equals("/api/students")) {
                    Map<String, String> qp = queryParams(uri);
                    String id = qp.get("id");
                    String name = qp.get("name");

                    if (id != null && !id.isBlank()) {
                        Optional<Student> opt = repo.findById(id);
                        if (opt.isEmpty()) {
                            respondJson(ex, 404, JsonUtil.toJson(Map.of("error","Not Found")));
                            return;
                        }
                        Student s = opt.get();
                        respondJson(ex, 200, JsonUtil.toJson(Map.of(
                                "id", s.getId(),
                                "name", s.getName(),
                                "yearOfBirth", s.getYearOfBirth(),
                                "major", s.getMajor()
                        )));
                        return;
                    }

                    if (name != null && !name.isBlank()) {
                        var names = repo.searchNamesContains(name);
                        String arr = jsonArrayOfStrings(names);
                        String json = "{\"names\":" + arr + "}";
                        respondJson(ex, 200, json);
                        return;
                    }

                    respondJson(ex, 400, JsonUtil.toJson(Map.of("error","Thiếu tham số id hoặc name")));
                    return;
                }

                // ======= DELETE =======
                // 1) DELETE /api/students/{id} → xóa 1 record
                if ("DELETE".equalsIgnoreCase(method) && path.startsWith("/api/students/")) {
                    String id = path.substring("/api/students/".length());
                    boolean ok = repo.deleteById(id);
                    if (!ok) {
                        respondJson(ex, 404, JsonUtil.toJson(Map.of("error","Not Found")));
                        return;
                    }
                    respondJson(ex, 200, JsonUtil.toJson(Map.of("deleted", true, "id", id)));
                    return;
                }

                // 2) DELETE /api/students?major=IT → xóa theo Ngành (bulk)
                if ("DELETE".equalsIgnoreCase(method) && path.equals("/api/students")) {
                    Map<String, String> qp = queryParams(uri);
                    String major = qp.get("major");
                    if (major == null || major.isBlank()) {
                        respondJson(ex, 400, JsonUtil.toJson(Map.of("error","Thiếu tham số major")));
                        return;
                    }
                    int n = repo.deleteByMajor(major);
                    respondJson(ex, 200, JsonUtil.toJson(Map.of("deletedCount", n, "major", major)));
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

    private static Map<String, String> queryParams(URI uri) {
        String q = uri.getRawQuery();
        Map<String, String> map = new HashMap<>();
        if (q == null || q.isEmpty()) return map;
        for (String pair : q.split("&")) {
            int idx = pair.indexOf('=');
            String k = idx > 0 ? URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8) : pair;
            String v = (idx > 0 && pair.length() > idx + 1)
                    ? URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8)
                    : "";
            map.put(k, v);
        }
        return map;
    }

    private static String jsonArrayOfStrings(List<String> list) {
        String body = list.stream()
                .map(s -> "\"" + s.replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(","));
        return "[" + body + "]";
    }

}