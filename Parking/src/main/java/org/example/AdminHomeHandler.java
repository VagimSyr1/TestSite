package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminHomeHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        StringBuilder parkingHtml = new StringBuilder();
        parkingHtml.append("""
<html>
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" type="text/css" href="/styles.css">
    <style>
        .parking-spot { display: inline-block; position: relative; width: 150px; height: 150px; margin: 10px; border: 2px solid transparent; }
        .occupied { border-color: red; cursor: pointer; }
        .occupied video { width: 100%; height: 100%; object-fit: cover; pointer-events: none; }
        .spot-id { position: absolute; top: 5px; right: 5px; background-color: #ff0000; padding: 2px 5px; border-radius: 3px; font-size: 14px; }
        .container { display: flex; flex-direction: column; align-items: center; }
        .logout-button { margin-bottom: 20px; }
        .welcome { font-size: 24px; margin-bottom: 20px; }
        .legend { margin-top: 20px; }
    </style>
</head>
<body>
    <div class="container">
        <button class="logout-button" onclick="location.href='/logout'">Выйти</button>
        <div class="welcome">Добро пожаловать, Администратор!</div>
        <div class="parking-section">
""");

        try (Connection connection = Database.getConnection()) {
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
                    case 0 -> "green"; // свободно
                    case 1 -> "yellow"; // в обработке
                    case 2 -> "red"; // занято
                    default -> "";
                };

                if (status == 2) { // Занятое место с видео
                    parkingHtml.append("<div class=\"parking-spot occupied\" ");
                    parkingHtml.append("onclick=\"confirmAction(").append(id).append(", 'evict', '")
                            .append(occupiedByUsername == null ? "Неизвестно" : occupiedByUsername)
                            .append("')\">");
                    parkingHtml.append("<video autoplay loop muted>");
                    parkingHtml.append("<source src=\"/videos/spot").append(id).append(".mp4\" type=\"video/mp4\">");
                    parkingHtml.append("Ваш браузер не поддерживает видео.");
                    parkingHtml.append("</video>");
                    parkingHtml.append("<div class=\"spot-id\">").append(id).append("</div>");
                    parkingHtml.append("</div>");
                } else if (status == 1) { // Место в обработке
                    parkingHtml.append("<div class=\"parking-spot ").append(colorClass).append("\" ");
                    parkingHtml.append("onclick=\"confirmAction(").append(id).append(", 'approveOrReject', '")
                            .append(occupiedByUsername == null ? "Неизвестно" : occupiedByUsername)
                            .append("')\">");
                    parkingHtml.append(id).append("</div>");
                } else { // Свободные места не кликабельны
                    parkingHtml.append("<div class=\"parking-spot ").append(colorClass).append("\">").append(id).append("</div>");
                }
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
        </div>
    </div>
    <script>
        function confirmAction(spotId, action, username) {
            if (action === 'approveOrReject') {
                const approve = confirm(`Разрешить место №${spotId} для пользователя ${username}?`);
                if (approve) {
                    fetch(`/approve?spotId=` + spotId, { method: 'POST' })
                        .then(response => {
                            if (response.ok) {
                                location.reload();
                            } else {
                                alert('Не удалось выполнить действие. Повторите попытку.');
                            }
                        });
                } else {
                    fetch(`/reject?spotId=` + spotId, { method: 'POST' })
                        .then(response => {
                            if (response.ok) {
                                location.reload();
                            } else {
                                alert('Не удалось выполнить действие. Повторите попытку.');
                            }
                        });
                }
            } else if (action === 'evict') {
                const evict = confirm(`Выгнать пользователя ${username} с места №${spotId}?`);
                if (evict) {
                    fetch(`/evict?spotId=` + spotId, { method: 'POST' })
                        .then(response => {
                            if (response.ok) {
                                location.reload();
                            } else {
                                alert('Не удалось выполнить действие. Повторите попытку.');
                            }
                        });
                }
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

