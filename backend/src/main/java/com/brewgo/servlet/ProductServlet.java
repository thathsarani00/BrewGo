package com.brewgo.servlet;

import com.brewgo.dao.ProductDao;
import com.brewgo.model.Product;
import com.brewgo.util.JsonUtil;

import javax.servlet.http.*;
import java.io.IOException;

public class ProductServlet extends HttpServlet {

    private final ProductDao productDao = new ProductDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                String catParam = req.getParameter("categoryId");
                Integer categoryId = (catParam != null && !catParam.isEmpty()) ? Integer.parseInt(catParam) : null;
                JsonUtil.writeJson(resp, 200, productDao.getAll(categoryId));
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Product p = productDao.getById(id);
                if (p == null) JsonUtil.writeError(resp, 404, "Product not found");
                else           JsonUtil.writeJson(resp, 200, p);
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid product ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Product p = JsonUtil.fromJson(JsonUtil.readBody(req), Product.class);
            if (p == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
            JsonUtil.writeJson(resp, 201, productDao.create(p));
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { JsonUtil.writeError(resp, 400, "Product ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            Product p = JsonUtil.fromJson(JsonUtil.readBody(req), Product.class);
            if (p == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
            Product updated = productDao.update(id, p);
            if (updated == null) JsonUtil.writeError(resp, 404, "Product not found");
            else                 JsonUtil.writeJson(resp, 200, updated);
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid product ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { JsonUtil.writeError(resp, 400, "Product ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = productDao.delete(id);
            if (!deleted) JsonUtil.writeError(resp, 404, "Product not found");
            else          JsonUtil.writeJson(resp, 200, java.util.Collections.singletonMap("message", "Deleted"));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid product ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }
}

