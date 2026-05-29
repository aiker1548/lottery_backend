package com.lottery.controller;

import com.lottery.service.DrawService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.NoSuchElementException;

public class DrawController extends BaseController {

    private final DrawService drawService;

    public DrawController(DrawService drawService) {
        this.drawService = drawService;
    }

    // POST /draws
    public void createDraw(HttpExchange exchange) throws IOException {
        try {
            var draw = drawService.createDraw();
            sendCreated(exchange, draw);
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }

    // GET /draws
    public void getActiveDraws(HttpExchange exchange) throws IOException {
        try {
            var draws = drawService.getActiveDraws();
            sendOk(exchange, draws);
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }

    // POST /draws/{id}/complete
    public void completeDraw(HttpExchange exchange) throws IOException {
        try {
            Long drawId = extractIdFromPath(exchange.getRequestURI().getPath(), 2);
            var draw = drawService.completeDraw(drawId);
            sendOk(exchange, draw);
        } catch (NoSuchElementException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (IllegalStateException e) {
            sendError(exchange, 409, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }
}
