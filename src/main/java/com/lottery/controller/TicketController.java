package com.lottery.controller;

import com.lottery.dto.CreateTicketRequest;
import com.lottery.service.TicketService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.NoSuchElementException;

public class TicketController extends BaseController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // POST /draws/{id}/tickets
    public void createTicket(HttpExchange exchange) throws IOException {
        try {
            Long drawId = extractIdFromPath(exchange.getRequestURI().getPath(), 2);
            CreateTicketRequest req = readBody(exchange, CreateTicketRequest.class);
            if (req == null || req.getCombination() == null) {
                sendError(exchange, 400, "Request body with 'combination' field is required");
                return;
            }
            var ticket = ticketService.createTicket(drawId, req.getCombination());
            sendCreated(exchange, ticket);
        } catch (NoSuchElementException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (IllegalStateException e) {
            sendError(exchange, 409, e.getMessage());
        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }

    // GET /tickets/{id}
    public void getTicket(HttpExchange exchange) throws IOException {
        try {
            Long ticketId = extractIdFromPath(exchange.getRequestURI().getPath(), 2);
            var ticket = ticketService.getTicket(ticketId);
            sendOk(exchange, ticket);
        } catch (NoSuchElementException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }
}
