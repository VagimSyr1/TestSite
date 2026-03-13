package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RejectHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            int spotId = Integer.parseInt(query.split("=")[1]);

            try (Connection connection = Database.getConnection()) {
                int userId = getUserIdFromSpot(spotId, connection);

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

    private int getUserIdFromSpot(int spotId, Connection connection) throws Exception {
        PreparedStatement statement = connection.prepareStatement("SELECT occupied_by FROM parking_spots WHERE id = ?");
        statement.setInt(1, spotId);
        ResultSet resultSet = statement.executeQuery();
        if (resultSet.next()) {
            return resultSet.getInt("occupied_by");
        }
        throw new IllegalStateException("No user found for the specified parking spot");
    }
}
