package com.hostelfood.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class StartupListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            DBConnection.initSchema();
            System.out.println(">>> Hostel Food Feedback: database ready");
        } catch (Throwable ex) {
            System.out.println(">>> DATABASE INIT FAILED: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
