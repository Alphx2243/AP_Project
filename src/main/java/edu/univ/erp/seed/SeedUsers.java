package edu.univ.erp.seed;

import edu.univ.erp.app.AppConfig;
import edu.univ.erp.auth.AuthService;
import edu.univ.erp.db.DBUtil;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

public class SeedUsers {
    public static void main(String[] args) {
        try {
            String adminPass = func1(args, 0, "SEED_ADMIN_PASS", "adminpass");
            String instPass = func1(args, 1, "SEED_INST_PASS", "instpass");
            String stu1Pass = func1(args, 2, "SEED_STU1_PASS", "stupass");
            String stu2Pass = func1(args, 3, "SEED_STU2_PASS", "stupass2");
            System.out.println("Using passwords: admin=" + func3(adminPass) + ", inst=" + func3(instPass) + ", stu1="
                    + func3(stu1Pass) + ", stu2=" + func3(stu2Pass));
            ensureAuthDatabaseExists();
            ensureUsersAuthTableExists();
            AuthService authService = new AuthService();
            createIfNotExists(authService, "admin1", "ADMIN", adminPass);
            createIfNotExists(authService, "inst1", "INSTRUCTOR", instPass);
            createIfNotExists(authService, "stu1", "STUDENT", stu1Pass);
            createIfNotExists(authService, "stu2", "STUDENT", stu2Pass);

            ensureInstructorProfile("inst1");

            ensureStudentProfile("stu1");
            ensureStudentProfile("stu2");

            System.out.println("Seeding finished");
        } catch (Exception e) {
            System.err.println("Seeding failed:");
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void createIfNotExists(AuthService as, String naam, String rl, String pass) {
        try {
            boolean ok = as.registerUser(naam, rl, pass);
            if (ok)
                System.out.println("Created user: " + naam + "(" + rl + ")");
            else {
                if (existsUser(naam))
                    System.out.println("User already exists: " + naam);
                else
                    System.out.println("registration false for: " + naam);
            }
        } catch (Exception e) {
            System.out.println("Error creating user " + naam + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean existsUser(String naam) {
        try (Connection c = DBUtil.getAuthConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT 1 FROM users_auth WHERE username=" + func2(naam) + " LIMIT 1")) {
            return rs.next();
        } catch (Exception e) {
            return false;
        }
    }

    private static Integer findUserId(String naam) {
        try (Connection c = DBUtil.getAuthConnection();
                Statement st = c.createStatement();
                ResultSet rs = st
                        .executeQuery("SELECT user_id FROM users_auth WHERE username=" + func2(naam) + " LIMIT 1")) {
            if (rs.next())
                return rs.getInt(1);
        } catch (Exception e) {
            System.out.println("Error finding user_id for " + naam + ": " + e.getMessage());
        }
        return null;
    }

    private static void ensureStudentProfile(String naam) {
        Integer id = findUserId(naam);
        if (id == null) {
            System.out.println("Cannot create student profile, user not found in auth: " + naam);
            return;
        }
        try (Connection c = DBUtil.getERPConnection();
                Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT 1 FROM students WHERE user_id=" + id + " LIMIT 1")) {
                if (rs.next()) {
                    System.out.println("Student profile already exists for " + naam + " (user_id=" + id + ")");
                    return;
                }
            }
            String r1 = "ROLL" + id;
            String sql = "INSERT INTO students(user_id, roll_no, program, year) VALUES (" + id + ", '" + r1
                    + "', 'B.Tech', 1)";
            st.executeUpdate(sql);
            System.out.println("Created student profile for " + naam + " (user_id=" + id + ")");
        } catch (Exception e) {
            System.out.println("Error creating student profile for " + naam + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void ensureInstructorProfile(String naam) {
        Integer id = findUserId(naam);
        if (id == null) {
            System.out.println("Cannot create instructor profile, user not found in auth: " + naam);
            return;
        }
        try (Connection c = DBUtil.getERPConnection();
                Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT 1 FROM instructors WHERE user_id=" + id + " LIMIT 1")) {
                if (rs.next()) {
                    System.out.println("Instructor profile already exists for " + naam + " (user_id=" + id + ")");
                    return;
                }
            }
            String qry = "INSERT INTO instructors(user_id, department) VALUES (" + id + ", 'CSE')";
            st.executeUpdate(qry);
            System.out.println("Created instructor profile for " + naam + " (user_id=" + id + ")");
        } catch (Exception e) {
            System.out.println("Error creating instructor profile for " + naam + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void ensureAuthDatabaseExists() throws Exception {
        String url = AppConfig.get("auth.jdbc.url"), user = AppConfig.get("auth.jdbc.user"),
                pass = AppConfig.get("auth.jdbc.pass");
        if (!url.startsWith("jdbc:mysql://")) {
            System.out.println("Auth URL incorrect: " + url);
            return;
        }

        String temp = url.substring("jdbc:mysql://".length());
        int idx = temp.indexOf('/');
        if (idx < 0) {
            System.out.println("Cannot parse DB name from URL: " + url);
            return;
        }
        String t2 = temp.substring(0, idx), rst = temp.substring(idx + 1), dbname;
        int flag = rst.indexOf('?');
        dbname = (flag >= 0 ? rst.substring(0, flag) : rst);

        String base = "jdbc:mysql://" + t2 + "/";

        System.out.println("Checking if database exists: " + dbname + "(connecting to " + base + ")");

        try (Connection c = DriverManager.getConnection(base, user, pass);
                Statement st = c.createStatement()) {
            String qry = "CREATE DATABASE IF NOT EXISTS `" + dbname + "`";
            st.execute(qry);
            System.out.println("Database exists: " + dbname);
        }
    }

    private static void ensureUsersAuthTableExists() throws Exception {
        try (Connection c = DBUtil.getAuthConnection()) {
            DatabaseMetaData md = c.getMetaData();
            try (ResultSet rs = md.getTables(null, null, "users_auth", new String[] { "TABLE" })) {
                if (rs.next()) {
                    System.out.println("users_auth table already exists.");
                    return;
                }
            }

            System.out.println("users_auth table not found. creating users_auth table");

            String mk = "CREATE TABLE IF NOT EXISTS users_auth(\n" + "  user_id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                    "  username VARCHAR(100) UNIQUE NOT NULL,\n"
                    + "  role ENUM('ADMIN','INSTRUCTOR','STUDENT') NOT NULL,\n" +
                    "  password_hash VARCHAR(255) NOT NULL,\n"
                    + "  status ENUM('ACTIVE','LOCKED','DISABLED') DEFAULT 'ACTIVE',\n" +
                    "  last_login TIMESTAMP NULL\n" + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            try (Statement st = c.createStatement()) {
                st.execute(mk);
            }

            System.out.println("Created users_auth table");
        }
    }

    private static String func1(String[] args, int idx, String envName, String def) {
        if (args != null && args.length > idx && args[idx] != null && !args[idx].isEmpty())
            return args[idx];
        String env = System.getenv(envName);
        if (env != null && env.length() != 0) {
            return env;
        }
        return def;
    }

    private static String func2(String s) {
        return ("'" + s.replace("'", "''") + "'");
    }

    private static String func3(String s) {
        if (s == null)
            return "null";
        else if (s.length() < 3)
            return "**";
        return (s.substring(0, 1) + "****" + s.substring(s.length() - 1));
    }
}
