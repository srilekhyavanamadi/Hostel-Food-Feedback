package com.hostelfood.servlet;

import com.hostelfood.dao.HostelDAO;
import com.hostelfood.util.Json;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Base class for all JSON API servlets. */
public abstract class ApiServlet extends HttpServlet {

    protected final HostelDAO dao = new HostelDAO();

    protected abstract void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException;

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            handle(req, resp, req.getMethod());
        } catch (SQLException e) {
            e.printStackTrace();
            fail(resp, 500, "Database error: " + e.getMessage());
        }
    }

    protected void send(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(Json.toJson(body));
    }

    protected void ok(HttpServletResponse resp, String msg) throws IOException {
        send(resp, 200, map("success", true, "message", msg));
    }

    protected void fail(HttpServletResponse resp, int status, String msg) throws IOException {
        send(resp, status, map("success", false, "message", msg));
    }

    protected static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(String.valueOf(kv[i]), kv[i + 1]);
        return m;
    }

    protected String p(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    protected long userId(HttpServletRequest req) {
        return ((Number) req.getSession().getAttribute("uid")).longValue();
    }

    protected boolean isAdmin(HttpServletRequest req) {
        return "ADMIN".equals(req.getSession().getAttribute("role"));
    }

    protected void methodNotAllowed(HttpServletResponse resp) throws IOException {
        fail(resp, 405, "Method not allowed.");
    }
}
