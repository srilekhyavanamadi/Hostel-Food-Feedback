package com.hostelfood.servlet;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Tells the front-end who is logged in. */
public class SessionServlet extends ApiServlet {

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {
        HttpSession s = req.getSession();
        send(resp, 200, map("success", true, "name", s.getAttribute("name"),
                "roll", s.getAttribute("roll"), "role", s.getAttribute("role")));
    }
}
