package com.hostelfood.filter;

import com.hostelfood.util.Json;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Access control: every /api/*, /student/* and /admin/* request needs a valid session
 * (except login / register / logout).  No-cache headers stop the Back button after logout.
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse resp = (HttpServletResponse) rs;
        req.setCharacterEncoding("UTF-8");

        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (path.equals("/api/login") || path.equals("/api/register") || path.equals("/api/logout")) {
            chain.doFilter(rq, rs);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("uid") != null;
        boolean isApi = path.startsWith("/api/");

        if (!loggedIn) {
            if (isApi) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("success", false);
                m.put("message", "Session expired. Please login again.");
                resp.setStatus(401);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write(Json.toJson(m));
            } else {
                resp.sendRedirect(req.getContextPath() + "/index.html?msg=login");
            }
            return;
        }

        String role = (String) session.getAttribute("role");
        if (path.startsWith("/admin/") && !"ADMIN".equals(role)) {
            resp.sendRedirect(req.getContextPath() + "/student/dashboard.html");
            return;
        }
        if (path.startsWith("/student/") && !"STUDENT".equals(role)) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard.html");
            return;
        }
        chain.doFilter(rq, rs);
    }
}
