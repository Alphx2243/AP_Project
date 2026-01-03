package edu.univ.erp.dao;
import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.Enrollment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class EnrollmentDAO{

    public boolean exists(int studentId, int sectionId){
        String qry="SELECT enrollment_id FROM enrollments WHERE student_id=? AND section_id=? AND status='ENROLLED'";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, studentId);
            ps.setInt(2, sectionId);
            try(ResultSet res=ps.executeQuery()){
                return (res.next());
            }
        } 
        catch(Exception e){
            e.printStackTrace(); 
            return false;
        }
    }

    public int countEnrolled(int sectionId){
        String qry="SELECT COUNT(*) AS cnt FROM enrollments WHERE section_id=? AND status='ENROLLED'";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, sectionId);
            try(ResultSet res=ps.executeQuery()){
                if(res.next()){
                    return (res.getInt("cnt"));
                }
            }
        } 
        catch(Exception e){
            e.printStackTrace();
        }
        return 0;
    }

    public boolean insert(int studentId, int sectionId){
        String qry ="INSERT INTO enrollments(student_id, section_id, status) VALUES(?, ?, 'ENROLLED') ON DUPLICATE KEY UPDATE status='ENROLLED', enrolled_on=CURRENT_TIMESTAMP";

        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, studentId);
            ps.setInt(2, sectionId);
            ps.executeUpdate();
            return true;
        }
        catch(Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public List<Enrollment> listByStudent(int studentId){
        List<Enrollment> out=new ArrayList<>();
        String qry="SELECT * FROM enrollments WHERE student_id=? AND status='ENROLLED'";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, studentId);
            try(ResultSet res=ps.executeQuery()){
                while(res.next()){
                    Enrollment e=new Enrollment();
                    e.setEnrollmentId(res.getInt("enrollment_id"));
                    e.setStudentId(res.getInt("student_id")); e.setSectionId(res.getInt("section_id"));
                    e.setStatus(res.getString("status")); e.setEnrolledOn(res.getTimestamp("enrolled_on"));
                    out.add(e);
                }
            }
        } 
        catch(Exception e){
            e.printStackTrace();
        }
        return out;
    }

    public List<Enrollment> listAllByStudent(int studentId){
        String qry="SELECT enrollment_id, student_id, section_id, status, enrolled_on FROM enrollments WHERE student_id=?";
        List<Enrollment> list=new ArrayList<>();
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, studentId);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    Enrollment e=new Enrollment();
                    e.setEnrollmentId(rs.getInt("enrollment_id"));
                    e.setStudentId(rs.getInt("student_id"));
                    e.setSectionId(rs.getInt("section_id"));
                    e.setStatus(rs.getString("status"));        
                    e.setEnrolledOn(rs.getTimestamp("enrolled_on"));
                    list.add(e);
                }
            }
        }
        catch(Exception ex){
            ex.printStackTrace();
        }
        return list;
    }


    public boolean drop(int studentId, int sectionId){
        String qry="UPDATE enrollments SET status='DROPPED' WHERE student_id=? AND section_id=? AND status='ENROLLED'";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, studentId); ps.setInt(2, sectionId);
            return (ps.executeUpdate()>0);
        } 
        catch(Exception e){
            e.printStackTrace(); 
            return false;
        }
    }
    public List<edu.univ.erp.domain.Enrollment> listBySection(int sectionId){
        List<edu.univ.erp.domain.Enrollment> out=new ArrayList<>();
        String qry="SELECT enrollment_id, student_id, section_id, status, enrolled_on FROM enrollments WHERE section_id=? AND status='ENROLLED'";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, sectionId);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    edu.univ.erp.domain.Enrollment e=new edu.univ.erp.domain.Enrollment();
                    e.setEnrollmentId(rs.getInt("enrollment_id")); e.setStudentId(rs.getInt("student_id"));
                    e.setSectionId(rs.getInt("section_id")); e.setStatus(rs.getString("status"));
                    e.setEnrolledOn(rs.getTimestamp("enrolled_on"));
                    out.add(e);
                }
            }
        } 
        catch(SQLException ex){
            ex.printStackTrace();
        }
        return out;
    }
    public Enrollment findById(int eid){
        String sql="SELECT enrollment_id, student_id, section_id, status, enrolled_on "+"FROM enrollments WHERE enrollment_id=?";
        try(Connection c=DBUtil.getERPConnection();
            PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, eid);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    Enrollment e=new Enrollment();
                    e.setEnrollmentId(rs.getInt("enrollment_id"));
                    e.setStudentId(rs.getInt("student_id")); e.setSectionId(rs.getInt("section_id"));
                    e.setStatus(rs.getString("status"));
                    e.setEnrolledOn(rs.getTimestamp("enrolled_on"));
                    return e;
                }
            }
        } 
        catch(Exception ex){
            ex.printStackTrace();
        }
        return null;
    }

}
