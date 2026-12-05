package com.hostelfood.servlet;

import com.hostelfood.util.Util;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class LoginServlet extends ApiServlet {

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {
        if (!"POST".equals(method)) { methodNotAllowed(resp); return; }

        String roll = p(req, "roll").toUpperCase();
        String pwd = req.getParameter("password");
        if (roll.isEmpty() || pwd == null || pwd.isEmpty()) {
            fail(resp, 400, "Roll number and password are required.");
            return;
        }

        Map<String, Object> user = dao.login(roll, Util.hash(pwd));
        if (user == null) {
            fail(resp, 401, "Invalid roll number or password.");
            return;
        }

        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        HttpSession s = req.getSession(true);
        s.setAttribute("uid", user.get("id"));
        s.setAttribute("roll", user.get("roll_no"));
        s.setAttribute("name", user.get("full_name"));
        s.setAttribute("role", user.get("user_role"));

        boolean admin = "ADMIN".equals(user.get("user_role"));
        send(resp, 200, map("success", true, "message", "Login successful",
                "name", user.get("full_name"), "role", user.get("user_role"),
                "redirect", admin ? "admin/dashboard.html" : "student/dashboard.html"));
    }
}
