package edu.univ.erp.dao;

import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.Section;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.regex.*;

public class SectionDAO {

    public List<Section> listAll() {
        List<Section> out = new ArrayList<>();
        String qry = "SELECT * FROM sections";
        try (Connection c = DBUtil.getERPConnection();
                PreparedStatement ps = c.prepareStatement(qry);
                ResultSet res = ps.executeQuery()) {
            while (res.next()) {
                Section s = map(res);
                out.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }

    public Section findById(int id) {
        String qry = "SELECT * FROM sections WHERE section_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, id);
            try (ResultSet res = ps.executeQuery()) {
                if (res.next()) {
                    return map(res);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public int create(Section s) {
        String qry = "INSERT INTO sections(course_id, instructor_id, capacity, semester, year, drop_deadline, meetings, class_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getERPConnection();
                PreparedStatement ps = c.prepareStatement(qry, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getCourseId());
            ps.setInt(3, s.getCapacity());
            ps.setObject(5, s.getYear(), Types.INTEGER);

            if (s.getInstructorId() != null) {
                ps.setInt(2, s.getInstructorId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            if (s.getSemester() != null) {
                ps.setString(4, s.getSemester());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            if (s.getDropDeadline() != null) {
                ps.setDate(6, s.getDropDeadline());
            } else {
                ps.setNull(6, Types.DATE);
            }

            if (s.getMeetings() != null) {
                ps.setString(7, s.getMeetings());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }

            if (s.getClassType() != null) {
                ps.setString(8, s.getClassType());
            } else {
                ps.setNull(8, Types.VARCHAR);
            }

            int affected = ps.executeUpdate();
            if (affected == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return (keys.getInt(1));
                } else {
                    return -1;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return -1;
        }
    }

    public boolean deleteById(int sectionId) {
        String deleteEnrollments = "DELETE FROM enrollments WHERE section_id=?";
        String qry = "DELETE FROM sections WHERE section_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            c.setAutoCommit(false);
            try (PreparedStatement ps1 = c.prepareStatement(deleteEnrollments)) {
                ps1.setInt(1, sectionId);
                ps1.executeUpdate();
            }
            int flag;
            try (PreparedStatement ps2 = c.prepareStatement(qry)) {
                ps2.setInt(1, sectionId);
                flag = ps2.executeUpdate();
            }
            c.commit();
            return flag >= 1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private Section map(ResultSet res) throws SQLException {
        Section s = new Section();
        ResultSetMetaData md = res.getMetaData();
        int colCount = md.getColumnCount();
        Set<String> cols = new HashSet<>(colCount);
        for (int i = 1; i <= colCount; i++) {
            cols.add(md.getColumnLabel(i).toLowerCase());
        }

        if (cols.contains("section_id")) {
            s.setSectionId(res.getInt("section_id"));
        }
        if (cols.contains("course_id")) {
            s.setCourseId(res.getInt("course_id"));
        }
        if (cols.contains("capacity")) {
            s.setCapacity(res.getInt("capacity"));
        }
        if (cols.contains("semester")) {
            s.setSemester(res.getString("semester"));
        }
        if (cols.contains("year")) {
            s.setYear(res.getInt("year"));
        }
        if (cols.contains("drop_deadline")) {
            s.setDropDeadline(res.getDate("drop_deadline"));
        }
        if (cols.contains("instructor_id")) {
            int v = res.getInt("instructor_id");
            if (!res.wasNull())
                s.setInstructorId(v);
        }
        if (cols.contains("class_type")) {
            s.setClassType(res.getString("class_type"));
        }

        String meetingsJson = null;
        if (cols.contains("meetings")) {
            meetingsJson = res.getString("meetings");
            s.setMeetings(meetingsJson);
        }

        String room = null;
        if (cols.contains("room")) {
            room = res.getString("room");
        } else if (meetingsJson != null && !meetingsJson.trim().isEmpty()) {
            Matcher m = Pattern.compile("\"room\"\\s*:\\s*\"([^\"]+)\"", Pattern.CASE_INSENSITIVE)
                    .matcher(meetingsJson);
            if (m.find()) {
                room = m.group(1);
            }
        }
        s.setRoom((room == null) ? "" : room);

        String dayOfWeek = null;
        if (cols.contains("day_of_week")) {
            dayOfWeek = res.getString("day_of_week");
        } else if (meetingsJson != null && !meetingsJson.trim().isEmpty()) {
            Matcher m2 = Pattern.compile("\"day_of_week\"\\s*:\\s*\"([^\"]+)\"", Pattern.CASE_INSENSITIVE)
                    .matcher(meetingsJson);
            if (m2.find()) {
                dayOfWeek = m2.group(1);
            } else {
                m2 = Pattern.compile("\"day\"\\s*:\\s*\"([^\"]+)\"", Pattern.CASE_INSENSITIVE).matcher(meetingsJson);
                if (m2.find()) {
                    dayOfWeek = m2.group(1);
                }
            }
        }
        s.setDayOfWeek(dayOfWeek);

        if (meetingsJson != null && !meetingsJson.trim().isEmpty()) {
            Matcher mst = Pattern.compile("\"start_time\"\\s*:\\s*\"([^\"]+)\"", Pattern.CASE_INSENSITIVE)
                    .matcher(meetingsJson);
            if (mst.find()) {
                try {
                    s.setStartTime(java.sql.Time.valueOf(mst.group(1)));
                } catch (Exception e) {
                }
            }
            Matcher met = Pattern.compile("\"end_time\"\\s*:\\s*\"([^\"]+)\"", Pattern.CASE_INSENSITIVE)
                    .matcher(meetingsJson);
            if (met.find()) {
                try {
                    s.setEndTime(java.sql.Time.valueOf(met.group(1)));
                } catch (Exception e) {
                }
            }
        }
        return s;
    }

    public boolean assignInstructor(int sectionId, int instructorId) {
        String qry = "UPDATE sections SET instructor_id=? WHERE section_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, instructorId);
            ps.setInt(2, sectionId);
            return (ps.executeUpdate() > 0);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public int deleteByCourseId(int courseId) {
        String qry = "DELETE FROM sections WHERE course_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, courseId);
            return (ps.executeUpdate());
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    public List<Section> findByInstructorId(int instructorId) {
        List<Section> out = new ArrayList<>();
        String qry = "SELECT * FROM sections WHERE instructor_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, instructorId);
            try (ResultSet res = ps.executeQuery()) {
                while (res.next()) {
                    out.add(map(res));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return out;
    }

    public List<Section> findByCourseId(int courseId) {
        String qry = "SELECT * FROM sections WHERE course_id=? ORDER BY section_id";
        List<Section> list = new ArrayList<>();

        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, courseId);
            try (ResultSet res = ps.executeQuery()) {
                while (res.next()) {
                    list.add(map(res));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Section> findAll() {
        String qry = "SELECT * FROM sections ORDER BY course_id, section_id";
        List<Section> list = new ArrayList<>();

        try (Connection c = DBUtil.getERPConnection();
                PreparedStatement ps = c.prepareStatement(qry);
                ResultSet res = ps.executeQuery()) {
            while (res.next()) {
                list.add(map(res));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Section s) {
        String qry = "UPDATE sections SET course_id=?, instructor_id=?, capacity=?, semester=?, year=?, drop_deadline=?, meetings=?, class_type=? WHERE section_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, s.getCourseId());
            ps.setInt(3, s.getCapacity());
            ps.setObject(5, s.getYear(), Types.INTEGER);
            ps.setInt(9, s.getSectionId());

            if (s.getInstructorId() != null) {
                ps.setInt(2, s.getInstructorId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            if (s.getSemester() != null) {
                ps.setString(4, s.getSemester());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            if (s.getDropDeadline() != null) {
                ps.setDate(6, s.getDropDeadline());
            } else {
                ps.setNull(6, Types.DATE);
            }

            if (s.getMeetings() != null) {
                ps.setString(7, s.getMeetings());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }

            if (s.getClassType() != null) {
                ps.setString(8, s.getClassType());
            } else {
                ps.setNull(8, Types.VARCHAR);
            }

            return (ps.executeUpdate() > 0);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

}
