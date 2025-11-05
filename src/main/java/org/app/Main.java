package org.app;

public class Main {
    public static void main(String[] args) throws Exception {
        StudentApiServer server = new StudentApiServer();
        server.start(8080);
        System.out.println("Open http://localhost:8080 in your browser.");
        // keep running
    }
}