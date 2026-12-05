package com.hostelfood.servlet;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class StatsServlet extends ApiServlet {

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {
        if (!isAdmin(req)) { fail(resp, 403, "Admin only."); return; }
        Map<String, Object> m = dao.stats();
        m.put("success", true);
        send(resp, 200, m);
    }
}
