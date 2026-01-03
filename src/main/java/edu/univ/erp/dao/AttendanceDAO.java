package edu.univ.erp.dao;

import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.Attendance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public List<Attendance> listByEnrollment(int enrollmentId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE enrollment_id=? ORDER BY date DESC";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance a = new Attendance();
                    a.setAttendanceId(rs.getInt("attendance_id"));
                    a.setEnrollmentId(rs.getInt("enrollment_id"));
                    a.setDate(rs.getDate("date"));
                    a.setStatus(rs.getString("status"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getAttendancePercentage(int enrollmentId) {
        String sql = "SELECT " +
                "COUNT(CASE WHEN status='PRESENT' THEN 1 END) * 100.0 / NULLIF(COUNT(*), 0) as percentage " +
                "FROM attendance WHERE enrollment_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("percentage");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public boolean mark(int enrollmentId, Date date, boolean present) {
        String status = present ? "PRESENT" : "ABSENT";
        String sel = "SELECT attendance_id FROM attendance WHERE enrollment_id=? AND date=?";
        String ins = "INSERT INTO attendance(enrollment_id, date, status) VALUES(?, ?, ?)";
        String upd = "UPDATE attendance SET status=? WHERE attendance_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(sel)) {
            ps.setInt(1, enrollmentId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("attendance_id");
                    try (PreparedStatement pu = c.prepareStatement(upd)) {
                        pu.setString(1, status);
                        pu.setInt(2, id);
                        pu.executeUpdate();
                    }
                } else {
                    try (PreparedStatement pi = c.prepareStatement(ins)) {
                        pi.setInt(1, enrollmentId);
                        pi.setDate(2, date);
                        pi.setString(3, status);
                        pi.executeUpdate();
                    }
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
