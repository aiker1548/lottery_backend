package com.lottery;

import com.lottery.config.DatabaseConfig;
import com.lottery.controller.DrawController;
import com.lottery.controller.Router;
import com.lottery.controller.TicketController;
import com.lottery.repository.DrawRepository;
import com.lottery.repository.TicketRepository;
import com.lottery.service.DrawService;
import com.lottery.service.TicketService;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.Statement;

public class Application {

    public static void main(String[] args) throws Exception {
        initDatabase();

        DrawRepository drawRepository = new DrawRepository();
        TicketRepository ticketRepository = new TicketRepository();
        DrawService drawService = new DrawService(drawRepository, ticketRepository);
        TicketService ticketService = new TicketService(ticketRepository, drawRepository);
        DrawController drawController = new DrawController(drawService);
        TicketController ticketController = new TicketController(ticketService);
        Router router = new Router(drawController, ticketController);

        int port = Integer.parseInt(System.getenv().getOrDefault("SERVER_PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", router);
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("Lottery backend started on port " + port);
    }

    private static void initDatabase() throws Exception {
        String sql = new String(
                Application.class.getResourceAsStream("/init.sql").readAllBytes()
        );
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
        System.out.println("Database initialized");
    }
}
