package com.brewgo.servlet;

import com.brewgo.dao.RiderDao;
import com.brewgo.model.Rider;
import com.brewgo.util.JsonUtil;

import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

public class RiderServlet extends HttpServlet {

    private final RiderDao riderDao = new RiderDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                JsonUtil.writeJson(resp, 200, riderDao.getAll());
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Rider r = riderDao.getById(id);
                if (r == null) JsonUtil.writeError(resp, 404, "Rider not found");
                else           JsonUtil.writeJson(resp, 200, r);
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid rider ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Rider r = JsonUtil.fromJson(JsonUtil.readBody(req), Rider.class);
            if (r == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
            JsonUtil.writeJson(resp, 201, riderDao.create(r));
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    /** DELETE /api/riders/{id} */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { JsonUtil.writeError(resp, 400, "Rider ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean ok = riderDao.delete(id);
            if (!ok) JsonUtil.writeError(resp, 404, "Rider not found");
            else     JsonUtil.writeJson(resp, 200, java.util.Collections.singletonMap("deleted", true));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid rider ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    /** PUT /api/riders/{id}/status  body: { status }
     *  PUT /api/riders/{id}         body: { riderName, phone, vehicleNumber } */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) { JsonUtil.writeError(resp, 400, "Rider ID required"); return; }
        try {
            String[] parts = pathInfo.substring(1).split("/");
            int id = Integer.parseInt(parts[0]);
            if (parts.length > 1 && "status".equals(parts[1])) {
                // Status-only update
                @SuppressWarnings("unchecked")
                Map<String, String> body = JsonUtil.fromJson(JsonUtil.readBody(req), Map.class);
                if (body == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
                String status = body.getOrDefault("status", "AVAILABLE");
                boolean ok = riderDao.updateStatus(id, status);
                if (!ok) JsonUtil.writeError(resp, 404, "Rider not found");
                else     JsonUtil.writeJson(resp, 200, riderDao.getById(id));
            } else {
                // Full rider update
                Rider r = JsonUtil.fromJson(JsonUtil.readBody(req), Rider.class);
                if (r == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
                boolean ok = riderDao.update(id, r);
                if (!ok) JsonUtil.writeError(resp, 404, "Rider not found");
                else     JsonUtil.writeJson(resp, 200, riderDao.getById(id));
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid rider ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }
}
