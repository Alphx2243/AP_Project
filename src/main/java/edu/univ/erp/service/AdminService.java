package edu.univ.erp.service;

import java.sql.Types;
import edu.univ.erp.auth.AuthDAO;
import edu.univ.erp.dao.CourseDAO;
import edu.univ.erp.dao.SectionDAO;
import edu.univ.erp.dao.SettingsDAO;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.AuthUser;
import edu.univ.erp.auth.PasswordUtil;
import edu.univ.erp.db.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.List;

public class AdminService {
    private final AuthDAO authDAO = new AuthDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final SectionDAO sectionDAO = new SectionDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final edu.univ.erp.dao.SectionGradingDAO gradingDAO = new edu.univ.erp.dao.SectionGradingDAO();

    public void fixSchema() {
        try (Connection c = DBUtil.getERPConnection()) {
            DatabaseMetaData meta = c.getMetaData();
            try (ResultSet rs = meta.getColumns(null, null, "sections", "class_type")) {
                if (!rs.next()) {
                    try (Statement st = c.createStatement()) {
                        st.executeUpdate("ALTER TABLE sections ADD COLUMN class_type VARCHAR(50) AFTER meetings");
                    }
                }
            }
            try (ResultSet rs = meta.getColumns(null, null, "sections", "semester")) {
                if (rs.next()) {
                    int size = rs.getInt("COLUMN_SIZE");
                    if (size < 20) {
                        try (Statement st = c.createStatement()) {
                            st.executeUpdate("ALTER TABLE sections MODIFY COLUMN semester VARCHAR(50)");
                            System.out.println("Schema fixed: expanded semester column.");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int createAuthUser(String username, String role, String plainPassword, String extra, String program,
            int year) {
        String hash = PasswordUtil.hash(plainPassword);
        int userId = authDAO.createUserReturnId(username, role, hash);
        if (userId <= 0) {
            return -1;
        }

        Connection erpConn = null;
        try {
            if ("STUDENT".equalsIgnoreCase(role)) {
                erpConn = DBUtil.getERPConnection();
                String ins = "INSERT INTO students(user_id, roll_no, program, year) VALUES(?, ?, ?, ?)";
                try (PreparedStatement ps = erpConn.prepareStatement(ins)) {
                    ps.setInt(1, userId);
                    ps.setString(2, extra);
                    ps.setString(3, program);
                    ps.setObject(4, year);
                    ps.executeUpdate();
                }
            } else if ("INSTRUCTOR".equalsIgnoreCase(role)) {
                erpConn = DBUtil.getERPConnection();
                String ins = "INSERT INTO instructors(user_id, department) VALUES(?, ?)";
                try (PreparedStatement ps = erpConn.prepareStatement(ins)) {
                    ps.setInt(1, userId);
                    ps.setString(2, extra);
                    ps.executeUpdate();
                }
            }

            return userId;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                try (Connection ac = DBUtil.getAuthConnection();
                        PreparedStatement psDel = ac.prepareStatement("DELETE FROM users_auth WHERE user_id=?")) {
                    psDel.setInt(1, userId);
                    psDel.executeUpdate();
                }
            } catch (Exception cleanupEx) {
                System.err.println("Cant cleanup for: " + userId);
                cleanupEx.printStackTrace();
            }
            return -1;
        } finally {
            if (erpConn != null) {
                try {
                    erpConn.close();
                } catch (SQLException sqle) {

                }
            }
        }
    }

    public int createCourse(Course c) {
        return courseDAO.create(c);
    }

    public int createSection(Section s) {
        return sectionDAO.create(s);
    }

    public boolean assignInstructor(int sectionId, int instructorId) {
        return sectionDAO.assignInstructor(sectionId, instructorId);
    }

    public boolean setMaintenance(boolean on) {
        return settingsDAO.setMaintenance(on);
    }

    public int createSectionWithGrading(Section s, String scheme) {
        int sid = sectionDAO.create(s);
        if (sid > 0 && scheme != null && !scheme.trim().isEmpty()) {
            java.util.Map<String, Double> weights = new java.util.HashMap<>();
            String[] parts = scheme.split(",");
            for (String p : parts) {
                String[] kv = p.split(":");
                if (kv.length == 2) {
                    try {
                        weights.put(kv[0].trim(), Double.parseDouble(kv[1].trim()));
                    } catch (Exception ex) {
                    }
                }
            }
            if (!weights.isEmpty()) {
                gradingDAO.replaceScheme(sid, weights);
            }
        }
        return sid;
    }

    public int createSectionWithJson(Section s, String meetingsJson) {
        if (s == null) {
            return -1;
        }
        s.setMeetings(meetingsJson);
        return sectionDAO.create(s);
    }

    public boolean deleteUserById(int userId) {
        try (Connection c = DBUtil.getERPConnection()) {
            c.setAutoCommit(false);
            try {

                String findEids = "SELECT enrollment_id FROM enrollments WHERE student_id=?";
                java.util.List<Integer> eids = new java.util.ArrayList<>();
                try (PreparedStatement ps = c.prepareStatement(findEids)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next())
                            eids.add(rs.getInt(1));
                    }
                }

                for (Integer eid : eids) {
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM attendance WHERE enrollment_id=?")) {
                        ps.setInt(1, eid);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM grades WHERE enrollment_id=?")) {
                        ps.setInt(1, eid);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM final_grades WHERE enrollment_id=?")) {
                        ps.setInt(1, eid);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = c.prepareStatement("DELETE FROM enrollments WHERE student_id=?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE user_id=?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c
                        .prepareStatement("UPDATE sections SET instructor_id=NULL WHERE instructor_id=?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement("DELETE FROM instructors WHERE user_id=?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                c.commit();
                return authDAO.deleteById(userId);
            } catch (Exception ex) {
                c.rollback();
                ex.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUserByUsername(String username) {
        AuthUser u = authDAO.findByUsername(username);
        if (u == null) {
            return false;
        }
        return deleteUserById(u.getUserId());
    }

    public boolean deleteCourse(int courseId) {
        try (Connection c = DBUtil.getERPConnection()) {
            c.setAutoCommit(false);
            try {

                String findSids = "SELECT section_id FROM sections WHERE course_id=?";
                java.util.List<Integer> sids = new java.util.ArrayList<>();
                try (PreparedStatement ps = c.prepareStatement(findSids)) {
                    ps.setInt(1, courseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next())
                            sids.add(rs.getInt(1));
                    }
                }

                for (Integer sid : sids) {
                    if (!deleteSectionRecursive(c, sid))
                        throw new Exception("Failed to delete section " + sid);
                }

                try (PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE course_id=?")) {
                    ps.setInt(1, courseId);
                    ps.executeUpdate();
                }

                c.commit();
                return true;
            } catch (Exception e) {
                c.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteSection(int sectionId) {
        try (Connection c = DBUtil.getERPConnection()) {
            c.setAutoCommit(false);
            try {
                if (!deleteSectionRecursive(c, sectionId))
                    throw new Exception("Recursive delete failed");
                c.commit();
                return true;
            } catch (Exception e) {
                c.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean deleteSectionRecursive(Connection c, int sid) throws SQLException {

        String findEids = "SELECT enrollment_id FROM enrollments WHERE section_id=?";
        java.util.List<Integer> eids = new java.util.ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(findEids)) {
            ps.setInt(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    eids.add(rs.getInt(1));
            }
        }

        for (Integer eid : eids) {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM attendance WHERE enrollment_id=?")) {
                ps.setInt(1, eid);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM grades WHERE enrollment_id=?")) {
                ps.setInt(1, eid);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM final_grades WHERE enrollment_id=?")) {
                ps.setInt(1, eid);
                ps.executeUpdate();
            }
        }

        try (PreparedStatement ps = c.prepareStatement("DELETE FROM enrollments WHERE section_id=?")) {
            ps.setInt(1, sid);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = c.prepareStatement("DELETE FROM section_grading_components WHERE section_id=?")) {
            ps.setInt(1, sid);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = c.prepareStatement("DELETE FROM sections WHERE section_id=?")) {
            ps.setInt(1, sid);
            return ps.executeUpdate() >= 0;
        }
    }

    public List<Course> getAllCourses() {
        return courseDAO.findAll();
    }

    public List<Section> getSectionsForCourse(int courseId) {
        return sectionDAO.findByCourseId(courseId);
    }

    public List<Section> getAllSections() {
        return sectionDAO.findAll();
    }

    public AuthUser findUserByUsername(String username) {
        return authDAO.findByUsername(username);
    }

    public List<AuthUser> getAllUsers() {
        return authDAO.findAll();
    }

    public boolean updateStudentInfo(int userId, String rollNo, String program, Integer year) {
        String sql = "UPDATE students SET roll_no=?, program=?, year=? WHERE user_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ps.setString(2, program);
            if (year != null) {
                ps.setInt(3, year);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, userId);
            int updated = ps.executeUpdate();
            return (updated > 0);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateInstructorInfo(int userId, String department) {
        String sql = "UPDATE instructors SET department=? WHERE user_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setInt(2, userId);
            int updated = ps.executeUpdate();
            return (updated > 0);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCourse(Course c) {
        return courseDAO.update(c);
    }

    public boolean updateSection(Section s) {
        return sectionDAO.update(s);
    }

    public java.util.Map<Integer, String[]> getStudentInfoMap() {
        java.util.Map<Integer, String[]> out = new java.util.HashMap<>();
        try (Connection c = DBUtil.getERPConnection();
                PreparedStatement ps = c.prepareStatement("SELECT user_id, roll_no, program, year FROM students");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.put(rs.getInt("user_id"),
                        new String[] { rs.getString("roll_no"), rs.getString("program"),
                                String.valueOf(rs.getInt("year")) });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }

    public java.util.Map<Integer, String> getInstructorInfoMap() {
        java.util.Map<Integer, String> out = new java.util.HashMap<>();
        try (Connection c = DBUtil.getERPConnection();
                PreparedStatement ps = c.prepareStatement("SELECT user_id, department FROM instructors");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.put(rs.getInt("user_id"), rs.getString("department"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }

    public int getStudentCount() {
        try (Connection c = DBUtil.getERPConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM students");
                ResultSet rs = ps.executeQuery()) {
            if (rs.next())
                return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getInstructorCount() {
        try (Connection c = DBUtil.getERPConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM instructors");
                ResultSet rs = ps.executeQuery()) {
            if (rs.next())
                return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getCourseCount() {
        return courseDAO.findAll().size();
    }

    public int getSectionCount() {
        return sectionDAO.findAll().size();
    }

    public boolean updateUserAuth(int userId, String role, String plainPassword) {
        boolean ok = true;
        if (role != null && !role.trim().isEmpty()) {
            if (!authDAO.updateRole(userId, role)) {
                ok = false;
            }
        }
        if (plainPassword != null && !plainPassword.trim().isEmpty()) {
            String hash = PasswordUtil.hash(plainPassword);
            if (!authDAO.updatePassword(userId, hash)) {
                ok = false;
            }
        }
        return ok;
    }
}
