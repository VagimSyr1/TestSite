package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class HomeHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = exchange.getRemoteAddress().toString();
        String username = SessionManager.getSession(sessionId);

        if (username == null) {
            exchange.getResponseHeaders().add("Location", "/login");
            exchange.sendResponseHeaders(302, -1);
            return;
        }

        StringBuilder parkingHtml = new StringBuilder();
        parkingHtml.append(String.format("""
        <html>
        <head>
            <meta charset="UTF-8">
            <link rel="stylesheet" type="text/css" href="/styles.css">
        </head>
        <body>
            <div class="container">
                <button class="logout-button" onclick="location.href='/logout'">Выйти</button>
                <div class="welcome">Добро пожаловать, %s!</div>
                <div class="parking-section">
        """, username));

        boolean userHasSpot = false;
        int userSpotId = -1;

        try (Connection connection = Database.getConnection()) {
            PreparedStatement userStatement = connection.prepareStatement(
                    "SELECT p.id FROM parking_spots p " +
                            "LEFT JOIN users u ON p.occupied_by = u.id " +
                            "WHERE u.username = ? AND (p.status = 1 OR p.status = 2)");
            userStatement.setString(1, username);
            ResultSet userResult = userStatement.executeQuery();

            if (userResult.next()) {
                userHasSpot = true;
                userSpotId = userResult.getInt("id");
            }

            PreparedStatement parkingStatement = connection.prepareStatement(
                    "SELECT p.id, p.status, p.occupied_by, u.username AS occupied_by_username " +
                            "FROM parking_spots p " +
                            "LEFT JOIN users u ON p.occupied_by = u.id");
            ResultSet rs = parkingStatement.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                int status = rs.getInt("status");
                String occupiedByUsername = rs.getString("occupied_by_username");

                String colorClass = switch (status) {
                    case 0 -> "green";
                    case 1 -> "yellow";
                    case 2 -> username.equals(occupiedByUsername) ? "blue" : "red";
                    default -> "";
                };

                boolean isInteractable = false;

                if (userHasSpot) {
                    isInteractable = id == userSpotId;
                } else {
                    isInteractable = status == 0;
                }

                parkingHtml.append("<div class=\"parking-spot ").append(colorClass).append("\" ");
                if (isInteractable) {
                    String action = (status == 0) ? "book" : "free";
                    parkingHtml.append("onclick=\"confirmAction('")
                            .append(action)
                            .append("', ")
                            .append(id)
                            .append(")\"");
                }
                parkingHtml.append(">").append(id).append("</div>");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        parkingHtml.append("""
            </div>
            <div class="legend">
                <div class="legend-title">Легенда:</div>
                <div class="legend-item"><div class="legend-color legend-green"></div>Свободно</div>
                <div class="legend-item"><div class="legend-color legend-yellow"></div>В обработке</div>
                <div class="legend-item"><div class="legend-color legend-red"></div>Занято</div>
                <div class="legend-item"><div class="legend-color legend-blue"></div>Занято вами</div>
            </div>
            </div>
            <script>
                function confirmAction(action, spotId) {
                    const message = action === 'book' 
                        ? `Вы уверены, что хотите занять место №${spotId}?` 
                        : `Вы уверены, что хотите освободить место №${spotId}?`;
                    if (confirm(message)) {
                        fetch(`/${action}?spotId=` + spotId, { method: 'POST' })
                            .then(response => {
                                if (response.ok) {
                                    location.reload();
                                } else {
                                    alert('Не удалось выполнить действие. Повторите попытку.');
                                }
                            });
                    }
                }
            </script>
            </body>
            </html>
            """);

        byte[] responseBytes = parkingHtml.toString().getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
}
