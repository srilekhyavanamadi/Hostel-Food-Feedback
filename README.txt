HOSTEL FOOD FEEDBACK SYSTEM
HTML + CSS + JavaScript | Java Servlets | DAO + JDBC | Tomcat | Apache Derby (built-in database)
============================================================================================

WAY 1 - RUN IN INTELLIJ (nothing to install except JDK 11+; no Tomcat needed)
  1. File > Open > select pom.xml > Open as Project > Trust Project.
  2. Wait for Maven to finish downloading (progress bar at the bottom).
     File > Project Structure > Project > SDK = JDK 11 or newer.
  3. Open src/main/java/com/hostelfood/Main.java and click the green arrow next to
     "public class Main" > Run 'Main.main()'.
  4. Browser opens:  http://localhost:8080/
     IMPORTANT: this URL has NO "/hostel-food-feedback" in it.
     If you have another Tomcat running on port 8080, stop it first.

WAY 2 - RUN THE READY-MADE WAR ON AN EXISTING TOMCAT (folder: deploy)
  Check your Tomcat version first (Tomcat's start page, or the folder name apache-tomcat-X.Y.Z).
    Tomcat 9.x            -> deploy/hostel-food-feedback.war
    Tomcat 10.x / 11.x    -> deploy/hostel-food-feedback-tomcat10.war  (rename it to hostel-food-feedback.war when copying)
  Copy the file into  <tomcat>/webapps/  and start Tomcat.
  (Windows + Tomcat installed as a service: right-click deploy/install-on-tomcat.bat > Run as administrator.
   It stops Tomcat, removes the old copy, installs the new WAR, starts Tomcat, shows the logs and opens the browser.
   If your Tomcat folder or service name is different, edit the first 2 lines of that file in Notepad.)
  Open:  http://localhost:8080/hostel-food-feedback/
  (Using the wrong WAR for your Tomcat version shows the pages but gives 404 for every action.)

LOGINS
  Admin / Warden : ADMIN / admin123
  Student        : click "Register here"

DATABASE
  Apache Derby, created automatically on first start in your home folder:
      <your user folder>/hostel-food-feedback-db
  Tables, sample weekly menu and admin account are inserted automatically.
  To reset all data: stop the app and delete that folder.
  Oracle (optional, source build only): util/DBConnection.java -> DB_TYPE = "ORACLE" and fill the 3 Oracle values.

FEATURES
  Student : daily menu | rate meals 1-5 stars with comments (one rating per meal per day)
            raise complaints (Hygiene / Food Quality / Portion Size / Menu Suggestion),
            with their name OR anonymously (warden cannot see who sent an anonymous complaint)
            track complaint status (Pending > In Progress > Resolved) + warden remarks
  Admin   : statistics + rating chart | add / edit / delete menu | all feedback (filter by meal)
            complaints (filter by status) with status update + remarks
  Security: session login, SHA-256 password hashing, AuthFilter on /student, /admin and /api,
            role checks, no-cache headers (Back button after logout), validation + clear messages

ARCHITECTURE
  Browser (HTML/CSS/JS, fetch+JSON) -> Servlets (/api/*) -> HostelDAO -> DBConnection (JDBC) -> Database
  Servlets, filter and listener are declared in WEB-INF/web.xml.

TESTED
  All servlet endpoints, login/logout, role checks, rating / complaint / menu workflows and the
  access control were tested over HTTP against a running container with the real database.
