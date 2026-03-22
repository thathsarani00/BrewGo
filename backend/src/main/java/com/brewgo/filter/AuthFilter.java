package com.brewgo.filter;

import com.brewgo.util.FirebaseUtil;
import com.brewgo.util.JsonUtil;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig fc) {
        FirebaseUtil.initialize();
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        // Skip auth for register / login — no token required
        // Skip auth for PayHere notify — this is a server-to-server callback (hash is verified inside the servlet)
        String path = request.getServletPath();
        if (path.startsWith("/api/auth/") || path.equals("/api/payhere/notify")) {
            chain.doFilter(req, res);
            return;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            JsonUtil.writeError(response, 401, "Missing or invalid Authorization header");
            return;
        }

        String token = header.substring(7);
        String uid   = FirebaseUtil.verifyToken(token);
        if (uid == null) {
            JsonUtil.writeError(response, 401, "Invalid or expired token");
            return;
        }

        // Make UID available to downstream servlets
        request.setAttribute("firebaseUid", uid);
        chain.doFilter(req, res);
    }

    @Override public void destroy() {}
}
