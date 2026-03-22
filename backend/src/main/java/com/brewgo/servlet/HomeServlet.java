package com.brewgo.servlet;

import com.brewgo.util.JsonUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", "BrewGo Backend");
        data.put("status", "UP");
        data.put("message", "Backend is running. Use /api/* endpoints for application data.");
        data.put("auth", "/api/* endpoints require a Firebase Bearer token except /api/auth/*.");
        data.put("health", "/health");
        JsonUtil.writeJson(resp, 200, data);
    }
}