package com.brewgo.servlet;

import com.brewgo.dao.CategoryDao;
import com.brewgo.model.Category;
import com.brewgo.util.JsonUtil;

import javax.servlet.http.*;
import java.io.IOException;

public class CategoryServlet extends HttpServlet {

    private final CategoryDao categoryDao = new CategoryDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                JsonUtil.writeJson(resp, 200, categoryDao.getAll());
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Category c = categoryDao.getById(id);
                if (c == null) JsonUtil.writeError(resp, 404, "Category not found");
                else           JsonUtil.writeJson(resp, 200, c);
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid category ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Category c = JsonUtil.fromJson(JsonUtil.readBody(req), Category.class);
            if (c == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
            JsonUtil.writeJson(resp, 201, categoryDao.create(c));
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { JsonUtil.writeError(resp, 400, "Category ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            Category c = JsonUtil.fromJson(JsonUtil.readBody(req), Category.class);
            if (c == null) { JsonUtil.writeError(resp, 400, "Invalid body"); return; }
            Category updated = categoryDao.update(id, c);
            if (updated == null) JsonUtil.writeError(resp, 404, "Category not found");
            else                 JsonUtil.writeJson(resp, 200, updated);
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid category ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) { JsonUtil.writeError(resp, 400, "Category ID required"); return; }
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = categoryDao.delete(id);
            if (!deleted) JsonUtil.writeError(resp, 404, "Category not found");
            else          JsonUtil.writeJson(resp, 200, java.util.Collections.singletonMap("message", "Deleted"));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, 400, "Invalid category ID");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }
}

