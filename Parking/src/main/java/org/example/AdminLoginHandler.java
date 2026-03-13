package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminLoginHandler implements HttpHandler {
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
                        .back-button { margin-top: 10px; padding: 10px 20px; background-color: #007BFF; color: white; border: none; border-radius: 5px; cursor: pointer; }
                        .back-button:hover { background-color: #0056b3; }
                    </style>
                    </head>
                    <body>
                    <div class=\"container\">
                        <h1>Вход для администратора</h1>
                        <form method=\"POST\" action=\"/adminLogin\" class=\"form\">
                            Пароль: <input type=\"password\" name=\"password\" required/><br><br>
                            <button type=\"submit\" class=\"submit-button\">Войти</button>
                        </form>
                        <button onclick=\"location.href='/login'\" class=\"back-button\">Назад на страницу входа</button>
                    </div>
                    </body>
                    </html>
                    """;
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        } else if ("POST".equals(exchange.getRequestMethod())) {
            String requestBody = new String(exchange.getRequestBody().readAllBytes());
            String password = requestBody.split("=")[1];

            try (Connection connection = Database.getConnection()) {
                PreparedStatement stmt = connection.prepareStatement("SELECT password FROM admin WHERE id = 1");
                ResultSet rs = stmt.executeQuery();

                if (rs.next() && rs.getString("password").equals(password)) {
                    exchange.getResponseHeaders().add("Location", "/adminHome");
                    exchange.sendResponseHeaders(302, -1);
                } else {
                    exchange.getResponseHeaders().add("Location", "/adminLogin");
                    exchange.sendResponseHeaders(302, -1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}