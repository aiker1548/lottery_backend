package com.lottery.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lottery.dto.ApiResponse;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public abstract class BaseController {

    protected static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(java.time.LocalDateTime.class,
                    (com.google.gson.JsonSerializer<java.time.LocalDateTime>) (src, type, ctx) ->
                            new com.google.gson.JsonPrimitive(src.toString()))
            .create();

    protected void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        String json = GSON.toJson(body);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    protected void sendOk(HttpExchange exchange, Object data) throws IOException {
        sendJson(exchange, 200, ApiResponse.ok(data));
    }

    protected void sendCreated(HttpExchange exchange, Object data) throws IOException {
        sendJson(exchange, 201, ApiResponse.ok(data));
    }

    protected void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, ApiResponse.error(message));
    }

    protected <T> T readBody(HttpExchange exchange, Class<T> clazz) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return GSON.fromJson(body, clazz);
        }
    }

    protected Long extractIdFromPath(String path, int segment) {
        String[] parts = path.split("/");
        try {
            return Long.parseLong(parts[segment]);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid ID in path");
        }
    }
}
