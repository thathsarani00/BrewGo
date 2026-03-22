package com.brewgo.servlet;

import com.brewgo.dao.OrderDao;
import com.brewgo.dao.UserDao;
import com.brewgo.model.Order;
import com.brewgo.model.User;
import com.brewgo.util.JsonUtil;

import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class OrderServlet extends HttpServlet {

    private final OrderDao orderDao = new OrderDao();
    private final UserDao  userDao  = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                JsonUtil.writeJson(resp, 200, orderDao.getAll());
                return;
            }
            if (pathInfo.startsWith("/user/")) {
                String segment = pathInfo.substring("/user/".length());
                List<Order> orders;
                try {
                    // Try int user_id first
                    orders = orderDao.getByUserId(Integer.parseInt(segment));
                } catch (NumberFormatException e) {
                    // Fallback: treat as firebase_uid
                    User user = userDao.findByFirebaseUid(segment);
                    if (user == null) { JsonUtil.writeError(resp, 404, "User not found"); return; }
                    orders = orderDao.getByUserId(user.getId());
                }
                JsonUtil.writeJson(resp, 200, orders);
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Order order = orderDao.getById(id);
                if (order == null) JsonUtil.writeError(resp, 404, "Order not found");
                else               JsonUtil.writeJson(resp, 200, order);
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid order ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String bodyStr = JsonUtil.readBody(req);
            Order order;
            try {
                order = JsonUtil.fromJson(bodyStr, Order.class);
            } catch (Exception parseEx) {
                // Fallback: Android may send userId as a String; parse manually
                @SuppressWarnings("unchecked")
                Map<String, Object> map = JsonUtil.fromJson(bodyStr, Map.class);
                if (map == null) { JsonUtil.writeError(resp, 400, "Invalid order body"); return; }
                order = new Order();
                if (map.get("totalAmount") instanceof Number)
                    order.setTotalAmount(((Number) map.get("totalAmount")).doubleValue());
                order.setPaymentMethod((String) map.get("paymentMethod"));
                order.setDeliveryType((String) map.get("deliveryType"));
                order.setDeliveryAddress((String) map.get("deliveryAddress"));
                // parse items
                if (map.get("items") != null) {
                    String itemsJson = JsonUtil.toJson(map.get("items"));
                    java.lang.reflect.Type listType =
                            new com.google.gson.reflect.TypeToken<java.util.List<com.brewgo.model.OrderItem>>(){}.getType();
                    order.setItems(JsonUtil.fromJsonType(itemsJson, listType));
                }
            }
            if (order == null) { JsonUtil.writeError(resp, 400, "Invalid order body"); return; }

            // Always resolve userId from Firebase token (more reliable & secure)
            if (order.getUserId() == 0) {
                String firebaseUid = (String) req.getAttribute("firebaseUid");
                if (firebaseUid != null && !firebaseUid.equals("dev_bypass")) {
                    User user = userDao.findByFirebaseUid(firebaseUid);
                    if (user == null) {
                        // Auto-register user from Firebase UID if not yet in DB
                        User newUser = new User();
                        newUser.setFirebaseUid(firebaseUid);
                        newUser.setRole("CUSTOMER");
                        user = userDao.create(newUser);
                    }
                    if (user != null) order.setUserId(user.getId());
                }
            }

            if (order.getUserId() == 0) {
                JsonUtil.writeError(resp, 400, "Could not resolve user. Please log in again.");
                return;
            }

            JsonUtil.writeJson(resp, 201, orderDao.create(order));
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Handles:  PUT /orders/{id}          body: { orderStatus, paymentStatus }
        //           PUT /orders/{id}/status    body: { status }  (admin panel)
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { JsonUtil.writeError(resp, 400, "Order ID required"); return; }
        try {
            String[] parts = pathInfo.substring(1).split("/");
            int id = Integer.parseInt(parts[0]);

            @SuppressWarnings("unchecked")
            Map<String, String> body = JsonUtil.fromJson(JsonUtil.readBody(req), Map.class);
            if (body == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }

            // Support both { status } (admin panel) and { orderStatus, paymentStatus }
            String orderStatus   = body.containsKey("status") ? body.get("status") : body.getOrDefault("orderStatus", "PENDING");
            String paymentStatus = body.getOrDefault("paymentStatus", null);

            boolean updated = orderDao.updateStatus(id, orderStatus, paymentStatus);
            if (!updated) JsonUtil.writeError(resp, 404, "Order not found");
            else          JsonUtil.writeJson(resp, 200, orderDao.getById(id));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid order ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }
}
