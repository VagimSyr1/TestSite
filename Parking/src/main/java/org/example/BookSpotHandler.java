package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.CallableStatement;

public class BookSpotHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            int spotId = Integer.parseInt(query.split("=")[1]);

            String sessionId = exchange.getRemoteAddress().toString();
            String username = SessionManager.getSession(sessionId);

            if (username == null) {
                exchange.sendResponseHeaders(403, -1);
                return;
            }

            try (Connection connection = Database.getConnection()) {
                CallableStatement stmt = connection.prepareCall("{CALL BookSpot(?, ?)}");
                stmt.setInt(1, getUserId(username, connection));
                stmt.setInt(2, spotId);
                stmt.execute();
            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
                return;
            }

            exchange.sendResponseHeaders(200, -1);
        }
    }

    private int getUserId(String username, Connection connection) throws Exception {
        var statement = connection.prepareStatement("SELECT id FROM users WHERE username = ?");
        statement.setString(1, username);
        var resultSet = statement.executeQuery();
        if (resultSet.next()) {
            return resultSet.getInt("id");
        } else {
            throw new IllegalStateException("User not found");
        }
    }
}

