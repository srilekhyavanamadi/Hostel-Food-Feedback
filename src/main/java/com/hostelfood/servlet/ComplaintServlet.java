package com.hostelfood.servlet;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * GET  : student -> own complaints, admin -> all complaints (optional ?status=)
 * POST : student raises a complaint;  admin with action=updateStatus changes status.
 */
public class ComplaintServlet extends ApiServlet {

    private static final List<String> CATEGORIES = Arrays.asList(
            "Hygiene", "Food Quality", "Portion Size", "Menu Suggestion");
    private static final List<String> STATUSES = Arrays.asList("PENDING", "IN_PROGRESS", "RESOLVED");

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {

        if ("GET".equals(method)) {
            send(resp, 200, map("success", true, "data",
                    isAdmin(req) ? dao.allComplaints(p(req, "status")) : dao.myComplaints(userId(req))));
            return;
        }
        if (!"POST".equals(method)) { methodNotAllowed(resp); return; }

        if ("updateStatus".equals(p(req, "action"))) {
            if (!isAdmin(req)) { fail(resp, 403, "Only the warden/admin can update complaint status."); return; }
            long id;
            try { id = Long.parseLong(p(req, "id")); } catch (NumberFormatException e) { fail(resp, 400, "Invalid complaint id."); return; }
            String status = p(req, "status");
            String remarks = p(req, "remarks");
            if (!STATUSES.contains(status)) { fail(resp, 400, "Invalid status."); return; }
            if (remarks.length() > 500) { fail(resp, 400, "Remarks too long (max 500)."); return; }
            String err = dao.updateComplaint(id, status, remarks);
            if (err != null) fail(resp, 404, err); else ok(resp, "Complaint status updated.");
            return;
        }

        if (isAdmin(req)) { fail(resp, 403, "Only students can raise complaints."); return; }
        String category = p(req, "category");
        String desc = p(req, "description");
        if (!CATEGORIES.contains(category)) { fail(resp, 400, "Please select a valid complaint category."); return; }
        if (desc.length() < 5) { fail(resp, 400, "Please describe your complaint (at least 5 characters)."); return; }
        if (desc.length() > 1000) { fail(resp, 400, "Description is too long (max 1000 characters)."); return; }

        boolean anonymous = "true".equals(p(req, "anonymous"));
        dao.raiseComplaint(userId(req), category, desc, anonymous);
        ok(resp, anonymous
                ? "Complaint submitted anonymously. The warden will not see your name. You can still track its status below."
                : "Complaint registered successfully. You can track its status below.");
    }
}
