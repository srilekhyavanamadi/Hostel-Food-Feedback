package com.hostelfood;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;

/**
 * Starts an embedded Tomcat 9 - no Tomcat installation needed.
 * IntelliJ: right-click this file > Run 'Main.main()'  then open  http://localhost:8080/
 */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = 8080;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isEmpty()) port = Integer.parseInt(envPort);

        File webapp = new File("src/main/webapp");
        if (!webapp.exists()) {
            System.out.println("ERROR: working directory must be the project folder (the one containing pom.xml).");
            System.out.println("Current folder: " + new File(".").getAbsolutePath());
            return;
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.setPort(port);
        tomcat.getConnector();

        // servlets, filter and listener are declared in WEB-INF/web.xml;
        // their classes are found on the normal classpath
        Context ctx = tomcat.addWebapp("", webapp.getAbsolutePath());
        ctx.setParentClassLoader(Main.class.getClassLoader());

        tomcat.start();
        String url = "http://localhost:" + port + "/";
        System.out.println("\n=============================================");
        System.out.println("  Hostel Food Feedback System is running");
        System.out.println("  Open  " + url);
        System.out.println("  Admin login : ADMIN / admin123");
        System.out.println("=============================================\n");

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception ignored) { }

        tomcat.getServer().await();
    }
}
