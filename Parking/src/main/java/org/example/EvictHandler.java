package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EvictHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            int spotId = Integer.parseInt(query.split("=")[1]);
            int userId = -1;

            try (Connection connection = Database.getConnection()) {
                PreparedStatement getUserStmt = connection.prepareStatement(
                        "SELECT occupied_by FROM parking_spots WHERE id = ?");
                getUserStmt.setInt(1, spotId);
                ResultSet rs = getUserStmt.executeQuery();

                if (rs.next()) {
                    userId = rs.getInt("occupied_by");
                }

                if (userId == -1) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }

                CallableStatement stmt = connection.prepareCall("{CALL FreeSpot(?, ?)}");
                stmt.setInt(1, userId);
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
}


