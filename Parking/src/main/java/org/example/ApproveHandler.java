package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.CallableStatement;

public class ApproveHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            int spotId = Integer.parseInt(query.split("=")[1]);

            try (Connection connection = Database.getConnection()) {
                CallableStatement stmt = connection.prepareCall("{CALL ApprovalSpot(?)}");
                stmt.setInt(1, spotId);
                stmt.execute();
            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
                return;
            }

            exchange.sendResponseHeaders(200, -1);
        }
    }
}

