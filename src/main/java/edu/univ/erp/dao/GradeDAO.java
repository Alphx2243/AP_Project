package edu.univ.erp.dao;
import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.Grade;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO{

    public boolean upsertGrade(int enrollmentId, String component, double score){
        String sel="SELECT grade_id FROM grades WHERE enrollment_id=? AND component=?";
        String ins="INSERT INTO grades(enrollment_id, component, score) VALUES(?, ?, ?)";
        String upd="UPDATE grades SET score=? WHERE grade_id=?";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(sel)){
            ps.setInt(1, enrollmentId);
            ps.setString(2, component);
            try(ResultSet res=ps.executeQuery()){
                if(res.next()){
                    int gid=res.getInt("grade_id");
                    try(PreparedStatement psu=c.prepareStatement(upd)){
                        psu.setDouble(1, score);
                        psu.setInt(2, gid);
                        psu.executeUpdate();
                    }
                } 
                else{
                    try(PreparedStatement psi=c.prepareStatement(ins)){
                        psi.setInt(1, enrollmentId);
                        psi.setString(2, component);
                        psi.setDouble(3, score);
                        psi.executeUpdate();
                    }
                }
            }
            return true;
        } 
        catch(Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public List<Grade> listByEnrollment(int enrollmentId){
        String qry="SELECT grade_id, enrollment_id, component, score FROM grades WHERE enrollment_id=? ORDER BY grade_id";
        List<Grade> list=new ArrayList<>();
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, enrollmentId);
            try(ResultSet res=ps.executeQuery()){
                while(res.next()){
                    Grade g=new Grade();
                    g.setGradeId(res.getInt("grade_id"));
                    g.setEnrollmentId(res.getInt("enrollment_id"));
                    g.setComponent(res.getString("component"));
                    double score=res.getDouble("score");
                    g.setScore(score);
                    list.add(g);
                }
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }
}
