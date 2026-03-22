package com.brewgo.servlet;

import com.brewgo.dao.UserDao;
import com.brewgo.model.User;
import com.brewgo.util.JsonUtil;

import javax.servlet.http.*;
import java.io.IOException;

public class RegisterServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User user = JsonUtil.fromJson(JsonUtil.readBody(req), User.class);
            if (user == null || user.getFirebaseUid() == null || user.getFirebaseUid().isEmpty()) {
                JsonUtil.writeError(resp, 400, "firebaseUid is required");
                return;
            }
            JsonUtil.writeJson(resp, 201, userDao.upsert(user));
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }
}
