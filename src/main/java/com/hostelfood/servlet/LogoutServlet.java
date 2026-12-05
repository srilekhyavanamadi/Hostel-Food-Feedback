package com.hostelfood.servlet;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

public class LogoutServlet extends ApiServlet {

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        ok(resp, "Logged out successfully.");
    }
}
