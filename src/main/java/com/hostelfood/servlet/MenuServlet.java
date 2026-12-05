package com.hostelfood.servlet;

import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/** GET: view menu (everyone).  POST action=add|update|delete: admin only. */
public class MenuServlet extends ApiServlet {

    private static final List<String> DAYS = Arrays.asList(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
    private static final List<String> MEALS = Arrays.asList("Breakfast", "Lunch", "Snacks", "Dinner");

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String method)
            throws SQLException, IOException {

        if ("GET".equals(method)) {
            send(resp, 200, map("success", true, "data", dao.menu(p(req, "day"))));
            return;
        }
        if (!"POST".equals(method)) { methodNotAllowed(resp); return; }
        if (!isAdmin(req)) { fail(resp, 403, "Only the warden/admin can manage the menu."); return; }

        String action = p(req, "action");
        if ("delete".equals(action)) {
            long id;
            try { id = Long.parseLong(p(req, "id")); } catch (NumberFormatException e) { fail(resp, 400, "Invalid menu id."); return; }
            String err = dao.deleteMenu(id);
            if (err != null) fail(resp, 404, err); else ok(resp, "Menu item deleted successfully.");
            return;
        }

        String day = p(req, "day"), meal = p(req, "meal"), item = p(req, "items");
        if (!DAYS.contains(day) || !MEALS.contains(meal) || item.isEmpty()) {
            fail(resp, 400, "Day, meal type and menu items are required.");
            return;
        }
        if (item.length() > 200) { fail(resp, 400, "Menu items text is too long (max 200)."); return; }

        if ("add".equals(action)) {
            String err = dao.addMenu(day, meal, item);
            if (err != null) fail(resp, 409, err); else ok(resp, "Menu item added successfully.");
        } else if ("update".equals(action)) {
            long id;
            try { id = Long.parseLong(p(req, "id")); } catch (NumberFormatException e) { fail(resp, 400, "Invalid menu id."); return; }
            String err = dao.updateMenu(id, day, meal, item);
            if (err != null) fail(resp, 409, err); else ok(resp, "Menu item updated successfully.");
        } else {
            fail(resp, 400, "Unknown action.");
        }
    }
}
