package com.hostelfood.servlet;

import com.hostelfood.util.Util;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

public class RegisterServlet extends ApiServlet {

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {
        if (!"POST".equals(method)) { methodNotAllowed(resp); return; }

        String roll = p(req, "roll").toUpperCase();
        String name = p(req, "name");
        String phone = p(req, "phone");
        String room = p(req, "room");
        String pwd = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        if (roll.isEmpty() || name.isEmpty() || phone.isEmpty() || room.isEmpty() || pwd == null || pwd.isEmpty()) {
            fail(resp, 400, "All fields are required.");
            return;
        }
        if (!phone.matches("\\d{10}")) { fail(resp, 400, "Phone number must be exactly 10 digits."); return; }
        if (pwd.length() < 4) { fail(resp, 400, "Password must be at least 4 characters."); return; }
        if (confirm != null && !pwd.equals(confirm)) { fail(resp, 400, "Passwords do not match."); return; }

        String err = dao.register(roll, name, phone, room, Util.hash(pwd));
        if (err != null) fail(resp, 409, err);
        else ok(resp, "Registration successful! You can now login.");
    }
}
