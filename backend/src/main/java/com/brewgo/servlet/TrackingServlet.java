package com.brewgo.servlet;

import com.brewgo.dao.TrackingDao;
import com.brewgo.model.TrackingLocation;
import com.brewgo.util.JsonUtil;

import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

public class TrackingServlet extends HttpServlet {

    private final TrackingDao trackingDao = new TrackingDao();

    /** GET /api/delivery/{orderId} */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int orderId = parseId(req);
            TrackingLocation loc = trackingDao.getByOrderId(orderId);
            if (loc == null) JsonUtil.writeError(resp, 404, "No delivery record found");
            else             JsonUtil.writeJson(resp, 200, loc);
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid order ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    /** POST /api/delivery — create delivery assignment */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            TrackingLocation d = JsonUtil.fromJson(JsonUtil.readBody(req), TrackingLocation.class);
            if (d == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
            JsonUtil.writeJson(resp, 201, trackingDao.create(d));
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    /** PUT /api/delivery/{orderId} — update rider location & status */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int orderId = parseId(req);
            @SuppressWarnings("unchecked")
            Map<String, Object> body = JsonUtil.fromJson(JsonUtil.readBody(req), Map.class);
            if (body == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
            double lat    = ((Number) body.getOrDefault("latitude",  0.0)).doubleValue();
            double lng    = ((Number) body.getOrDefault("longitude", 0.0)).doubleValue();
            String status = (String) body.getOrDefault("deliveryStatus", "ASSIGNED");
            boolean ok = trackingDao.updateLocation(orderId, lat, lng, status);
            if (!ok) JsonUtil.writeError(resp, 404, "No delivery record for this order");
            else     JsonUtil.writeJson(resp, 200, trackingDao.getByOrderId(orderId));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid order ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    private int parseId(HttpServletRequest req) {
        return Integer.parseInt(req.getPathInfo().substring(1));
    }
}
