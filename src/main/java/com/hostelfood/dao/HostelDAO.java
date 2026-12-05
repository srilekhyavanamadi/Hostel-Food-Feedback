package com.hostelfood.dao;

import com.hostelfood.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

/** Data Access Object - all SQL of the application lives here (portable: Derby + Oracle). */
public class HostelDAO {

    private static final String DAY_ORDER = "CASE m.day_of_week WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 "
            + "WHEN 'Wednesday' THEN 3 WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 WHEN 'Saturday' THEN 6 ELSE 7 END";
    private static final String MEAL_ORDER = "CASE m.meal_type WHEN 'Breakfast' THEN 1 WHEN 'Lunch' THEN 2 "
            + "WHEN 'Snacks' THEN 3 ELSE 4 END";

    // ================= generic helpers =================
    private List<Map<String, Object>> query(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                SimpleDateFormat fmt = new SimpleDateFormat("dd-MMM-yyyy HH:mm");
                List<Map<String, Object>> list = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= n; i++) {
                        int type = md.getColumnType(i);
                        Object v;
                        if (type == Types.TIMESTAMP || type == Types.DATE || type == Types.TIME
                                || type == Types.TIMESTAMP_WITH_TIMEZONE) {
                            Timestamp ts = rs.getTimestamp(i);
                            v = (ts == null) ? null : fmt.format(ts);
                        } else {
                            v = rs.getObject(i);
                            if (v instanceof BigDecimal) {
                                BigDecimal b = (BigDecimal) v;
                                v = (b.scale() <= 0) ? (Object) b.longValue() : (Object) b.doubleValue();
                            } else if (v != null && !(v instanceof Number) && !(v instanceof String)) {
                                v = v.toString();
                            }
                        }
                        row.put(md.getColumnLabel(i).toLowerCase(), v);
                    }
                    list.add(row);
                }
                return list;
            }
        }
    }

    private int update(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    private long num(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> r = query(sql, params);
        Object v = r.isEmpty() ? null : r.get(0).values().iterator().next();
        return v == null ? 0 : ((Number) v).longValue();
    }

    private static double round2(Object o) {
        if (o == null) return 0;
        return Math.round(((Number) o).doubleValue() * 100.0) / 100.0;
    }

    // ================= users =================
    public Map<String, Object> login(String roll, String pwdHash) throws SQLException {
        List<Map<String, Object>> r = query(
                "SELECT id, roll_no, full_name, user_role FROM app_users WHERE roll_no=? AND pwd=?", roll, pwdHash);
        return r.isEmpty() ? null : r.get(0);
    }

    /** @return null on success, otherwise an error message */
    public String register(String roll, String name, String phone, String room, String pwdHash) throws SQLException {
        try {
            update("INSERT INTO app_users(roll_no,full_name,phone,room_no,pwd,user_role) VALUES(?,?,?,?,?,'STUDENT')",
                    roll, name, phone, room, pwdHash);
            return null;
        } catch (SQLException e) {
            if (DBConnection.isDuplicate(e)) return "This roll number is already registered.";
            throw e;
        }
    }

    // ================= menu =================
    public List<Map<String, Object>> menu(String day) throws SQLException {
        boolean all = (day == null || day.isEmpty());
        String sql = "SELECT m.id, m.day_of_week, m.meal_type, m.item_name FROM menu_items m "
                + (all ? "" : "WHERE m.day_of_week=? ")
                + "ORDER BY " + DAY_ORDER + ", " + MEAL_ORDER;
        return all ? query(sql) : query(sql, day);
    }

    public String addMenu(String day, String meal, String item) throws SQLException {
        try {
            update("INSERT INTO menu_items(day_of_week,meal_type,item_name) VALUES(?,?,?)", day, meal, item);
            return null;
        } catch (SQLException e) {
            if (DBConnection.isDuplicate(e)) return "A menu already exists for " + day + " " + meal + ". Please edit it instead.";
            throw e;
        }
    }

    public String updateMenu(long id, String day, String meal, String item) throws SQLException {
        try {
            int n = update("UPDATE menu_items SET day_of_week=?, meal_type=?, item_name=? WHERE id=?", day, meal, item, id);
            return n == 0 ? "Menu item not found." : null;
        } catch (SQLException e) {
            if (DBConnection.isDuplicate(e)) return "A menu already exists for " + day + " " + meal + ".";
            throw e;
        }
    }

    public String deleteMenu(long id) throws SQLException {
        int n = update("DELETE FROM menu_items WHERE id=?", id);
        return n == 0 ? "Menu item not found." : null;
    }

    // ================= feedback =================
    public String submitFeedback(long userId, long menuId, int rating, String text) throws SQLException {
        if (num("SELECT COUNT(*) FROM menu_items WHERE id=?", menuId) == 0) return "Selected meal was not found.";
        Timestamp start = Timestamp.valueOf(LocalDate.now().atStartOfDay());
        Timestamp end = Timestamp.valueOf(LocalDate.now().plusDays(1).atStartOfDay());
        if (num("SELECT COUNT(*) FROM feedback WHERE user_id=? AND menu_id=? AND feedback_date>=? AND feedback_date<?",
                userId, menuId, start, end) > 0) return "You have already rated this meal today.";
        update("INSERT INTO feedback(user_id,menu_id,rating,feedback_text) VALUES(?,?,?,?)",
                userId, menuId, rating, text);
        return null;
    }

    public List<Map<String, Object>> myFeedback(long userId) throws SQLException {
        return query("SELECT f.id, f.feedback_date AS fdate, m.day_of_week, "
                + "m.meal_type, m.item_name, f.rating, f.feedback_text FROM feedback f "
                + "JOIN menu_items m ON f.menu_id=m.id WHERE f.user_id=? ORDER BY f.id DESC", userId);
    }

    public List<Map<String, Object>> allFeedback() throws SQLException {
        return query("SELECT f.id, f.feedback_date AS fdate, u.full_name, u.roll_no, "
                + "m.day_of_week, m.meal_type, m.item_name, f.rating, f.feedback_text FROM feedback f "
                + "JOIN menu_items m ON f.menu_id=m.id JOIN app_users u ON f.user_id=u.id ORDER BY f.id DESC");
    }

    // ================= complaints =================
    public void raiseComplaint(long userId, String category, String description, boolean anonymous) throws SQLException {
        update("INSERT INTO complaints(user_id,category,description,status,is_anonymous) VALUES(?,?,?,'PENDING',?)",
                userId, category, description, anonymous ? 1 : 0);
    }

    public List<Map<String, Object>> myComplaints(long userId) throws SQLException {
        return query("SELECT id, category, description, status, admin_remarks, created_on, updated_on, is_anonymous "
                + "FROM complaints WHERE user_id=? ORDER BY id DESC", userId);
    }

    public List<Map<String, Object>> allComplaints(String status) throws SQLException {
        boolean all = (status == null || status.isEmpty());
        String sql = "SELECT c.id, u.full_name, u.roll_no, u.room_no, c.category, c.description, c.status, "
                + "c.admin_remarks, c.created_on, c.is_anonymous "
                + "FROM complaints c JOIN app_users u ON c.user_id=u.id "
                + (all ? "" : "WHERE c.status=? ") + "ORDER BY c.id DESC";
        List<Map<String, Object>> rows = all ? query(sql) : query(sql, status);
        // anonymous complaints: the warden must never see who sent them
        for (Map<String, Object> r : rows) {
            Object a = r.get("is_anonymous");
            if (a instanceof Number && ((Number) a).intValue() == 1) {
                r.put("full_name", "Anonymous");
                r.put("roll_no", "-");
                r.put("room_no", "-");
            }
        }
        return rows;
    }

    public String updateComplaint(long id, String status, String remarks) throws SQLException {
        int n = update("UPDATE complaints SET status=?, admin_remarks=?, updated_on=CURRENT_TIMESTAMP WHERE id=?",
                status, remarks, id);
        return n == 0 ? "Complaint not found." : null;
    }

    // ================= statistics =================
    public Map<String, Object> stats() throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("students", num("SELECT COUNT(*) FROM app_users WHERE user_role='STUDENT'"));
        m.put("feedbackCount", num("SELECT COUNT(*) FROM feedback"));
        List<Map<String, Object>> avg = query("SELECT AVG(rating * 1.0) AS avg_rating FROM feedback");
        m.put("avgRating", round2(avg.get(0).get("avg_rating")));
        m.put("pending", num("SELECT COUNT(*) FROM complaints WHERE status='PENDING'"));
        m.put("inProgress", num("SELECT COUNT(*) FROM complaints WHERE status='IN_PROGRESS'"));
        m.put("resolved", num("SELECT COUNT(*) FROM complaints WHERE status='RESOLVED'"));
        List<Map<String, Object>> byMeal = query("SELECT m.meal_type, AVG(f.rating * 1.0) AS avg_rating, COUNT(*) AS cnt "
                + "FROM feedback f JOIN menu_items m ON f.menu_id=m.id GROUP BY m.meal_type");
        for (Map<String, Object> row : byMeal) row.put("avg_rating", round2(row.get("avg_rating")));
        m.put("byMeal", byMeal);
        return m;
    }
}
