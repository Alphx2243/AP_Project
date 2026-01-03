package edu.univ.erp.dao;

import edu.univ.erp.db.DBUtil;
import java.sql.*;

public class StudentDAO {
    public String getRollNo(int userId) {
        String qry = "SELECT roll_no FROM students WHERE user_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, userId);
            try (ResultSet res = ps.executeQuery()) {
                if (res.next())
                    return res.getString("roll_no");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "N/A";
    }

    public String getProgram(int userId) {
        String qry = "SELECT program FROM students WHERE user_id=?";
        try (Connection c = DBUtil.getERPConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, userId);
            try (ResultSet res = ps.executeQuery()) {
                if (res.next())
                    return res.getString("program");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "N/A";
    }
}
