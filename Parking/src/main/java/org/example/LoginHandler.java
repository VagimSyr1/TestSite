package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            String response = """
                    <html>
                    <head>
                    <meta charset=\"UTF-8\">
                    <style>
                        .container { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100vh; }
                        .form { text-align: center; border: 1px solid #ccc; padding: 20px; border-radius: 10px; background-color: #f9f9f9; }
                        .submit-button { margin-top: 10px; padding: 10px 20px; background-color: #4CAF50; color: white; border: none; border-radius: 5px; cursor: pointer; }
                        .submit-button:hover { background-color: #45a049; }
                        .link-button { margin-top: 10px; padding: 10px 20px; background-color: #007BFF; color: white; border: none; border-radius: 5px; cursor: pointer; }
                        .link-button:hover { background-color: #0056b3; }
                    </style>
                    </head>
                    <body>
                    <div class=\"container\">
                        <h1>Вход</h1>
                        <form method=\"POST\" action=\"/login\" class=\"form\">
                            Имя пользователя: <input type=\"text\" name=\"username\" required/><br><br>
                            Пароль: <input type=\"password\" name=\"password\" required/><br><br>
                            <button type=\"submit\" class=\"submit-button\">Войти</button>
                        </form>
                        <button onclick=\"location.href='/register'\" class=\"link-button\">Регистрация</button>
                        <button onclick=\"location.href='/adminLogin'\" class=\"link-button\">Вход для администратора</button>
                    </div>
                    </body>
                    </html>
                    """;
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        } else if ("POST".equals(exchange.getRequestMethod())) {
            InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
            BufferedReader br = new BufferedReader(isr);
            String[] params = br.readLine().split("&");

            String username = params[0].split("=")[1];
            String password = params[1].split("=")[1];

            try (Connection connection = Database.getConnection()) {
                PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?");
                statement.setString(1, username);
                statement.setString(2, password);
                ResultSet rs = statement.executeQuery();

                if (rs.next()) {
                    String sessionId = exchange.getRemoteAddress().toString();
                    SessionManager.setSession(sessionId, username);

                    exchange.getResponseHeaders().add("Location", "/home");
                    exchange.sendResponseHeaders(302, -1);
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            exchange.getResponseHeaders().add("Location", "/login");
            exchange.sendResponseHeaders(302, -1);
        }
    }
}


