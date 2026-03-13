package org.example;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/adminLogin", new AdminLoginHandler());
        server.createContext("/home", new HomeHandler());
        server.createContext("/adminHome", new AdminHomeHandler());
        server.createContext("/logout", new LogoutHandler());
        server.createContext("/approve", new ApproveHandler());
        server.createContext("/reject", new RejectHandler());
        server.createContext("/evict", new EvictHandler());
        server.createContext("/styles.css", new CssHandler());
        server.createContext("/book", new BookSpotHandler());
        server.createContext("/free", new FreeSpotHandler());
        server.createContext("/videos", new StaticHandler("src/main/resources/static/videos"));

        server.setExecutor(null);
        server.start();
        System.out.println("Сервер запущен на http://localhost:8080/login");
    }
}


