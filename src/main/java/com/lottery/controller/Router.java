package com.lottery.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

/**
 * Routes incoming HTTP requests to the appropriate controller method
 * based on method and URI path pattern.
 *
 * Supported routes:
 *   POST   /draws                    -> createDraw
 *   GET    /draws                    -> getActiveDraws
 *   POST   /draws/{id}/tickets       -> createTicket
 *   POST   /draws/{id}/complete      -> completeDraw
 *   GET    /tickets/{id}             -> getTicket
 */
public class Router implements HttpHandler {

    private final DrawController drawController;
    private final TicketController ticketController;
    private final BaseController base = new BaseController() {};

    public Router(DrawController drawController, TicketController ticketController) {
        this.drawController = drawController;
        this.ticketController = ticketController;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Strip trailing slash
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }

        String[] parts = path.split("/");

        try {
            if (method.equals("POST") && path.equals("/draws")) {
                drawController.createDraw(exchange);

            } else if (method.equals("GET") && path.equals("/draws")) {
                drawController.getActiveDraws(exchange);

            } else if (method.equals("POST") && parts.length == 4
                    && parts[1].equals("draws") && parts[3].equals("tickets")) {
                ticketController.createTicket(exchange);

            } else if (method.equals("POST") && parts.length == 4
                    && parts[1].equals("draws") && parts[3].equals("complete")) {
                drawController.completeDraw(exchange);

            } else if (method.equals("GET") && parts.length == 3
                    && parts[1].equals("tickets")) {
                ticketController.getTicket(exchange);

            } else {
                base.sendError(exchange, 404, "Route not found: " + method + " " + path);
            }
        } catch (Exception e) {
            base.sendError(exchange, 500, "Internal server error");
        }
    }
}
