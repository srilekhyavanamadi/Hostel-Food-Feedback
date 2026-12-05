package com.hostelfood.servlet;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Student: submit / view own feedback.  Admin: view all feedback. */
public class FeedbackServlet extends ApiServlet {

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {

        if ("GET".equals(method)) {
            send(resp, 200, map("success", true,
                    "data", isAdmin(req) ? dao.allFeedback() : dao.myFeedback(userId(req))));
            return;
        }
        if (!"POST".equals(method)) { methodNotAllowed(resp); return; }
        if (isAdmin(req)) { fail(resp, 403, "Only students can submit feedback."); return; }

        long menuId;
        int rating;
        try {
            menuId = Long.parseLong(p(req, "menuId"));
            rating = Integer.parseInt(p(req, "rating"));
        } catch (NumberFormatException e) {
            fail(resp, 400, "Please select a meal and give a rating.");
            return;
        }
        if (rating < 1 || rating > 5) { fail(resp, 400, "Rating must be between 1 and 5."); return; }
        String text = p(req, "text");
        if (text.length() > 500) { fail(resp, 400, "Comments are too long (max 500 characters)."); return; }

        String err = dao.submitFeedback(userId(req), menuId, rating, text);
        if (err != null) fail(resp, 409, err); else ok(resp, "Thank you! Your feedback has been submitted.");
    }
}
