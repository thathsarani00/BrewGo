package com.brewgo.servlet;

import com.brewgo.dao.PaymentDao;
import com.brewgo.util.JsonUtil;

import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

public class PaymentServlet extends HttpServlet {

    private final PaymentDao paymentDao = new PaymentDao();

    /** GET /api/payments/{orderId} */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int orderId = Integer.parseInt(req.getPathInfo().substring(1));
            com.brewgo.model.Payment p = paymentDao.getByOrderId(orderId);
            if (p == null) JsonUtil.writeError(resp, 404, "Payment not found");
            else           JsonUtil.writeJson(resp, 200, p);
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid order ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    /** PUT /api/payments/{orderId}  body: { paymentStatus } */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int orderId = Integer.parseInt(req.getPathInfo().substring(1));
            @SuppressWarnings("unchecked")
            Map<String, String> body = JsonUtil.fromJson(JsonUtil.readBody(req), Map.class);
            if (body == null || !body.containsKey("paymentStatus")) {
                JsonUtil.writeError(resp, 400, "paymentStatus is required");
                return;
            }
            boolean ok = paymentDao.updateStatus(orderId, body.get("paymentStatus"));
            if (!ok) JsonUtil.writeError(resp, 404, "Payment not found");
            else     JsonUtil.writeJson(resp, 200, paymentDao.getByOrderId(orderId));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid order ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }
}
