package edu.univ.erp.dao;
import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class CourseDAO{

    public List<Course> listAll(){
        List<Course> out=new ArrayList<>();
        String qry="SELECT course_id, code, title, credits FROM courses";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry);ResultSet res=ps.executeQuery()){
            while(res.next()){
                out.add(new Course(res.getInt("course_id"),res.getString("code"), res.getString("title"),res.getInt("credits")));
            }
        } 
        catch(Exception e){
            e.printStackTrace();
        }
        return out;
    }

    public int create(Course course){
        String qry="INSERT INTO courses (code,title,credits) VALUES (?, ?, ?)";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, course.getCode());
            ps.setString(2, course.getTitle()); ps.setInt(3, course.getCredits());
            ps.executeUpdate();
            try(ResultSet res=ps.getGeneratedKeys()){
                if(res.next()){
                    return (res.getInt(1));
                }
            }
        } 
        catch(Exception e){
            e.printStackTrace();
        }
        return -1;
    }

    public Course findById(int id){
        String qry="SELECT course_id, code, title, credits FROM courses WHERE course_id=?";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, id);
            try(ResultSet res=ps.executeQuery()){
                if(res.next()){
                    return (new Course(res.getInt("course_id"),res.getString("code"), res.getString("title"), res.getInt("credits")));
                }
            }
        } 
        catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }

    public boolean deleteById(int courseId){
        String qry="DELETE FROM courses WHERE course_id=?";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, courseId);
            int r=ps.executeUpdate();
            return (r>0);
        } 
        catch (Exception ex){
            ex.printStackTrace();
            return false;
        }
    }

    public List<Course> findAll(){
        String qry="SELECT course_id, code, title, credits FROM courses ORDER BY code";
        List<Course> result=new ArrayList<>();
    
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry);ResultSet res=ps.executeQuery()){
            while(res.next()){
                Course course=new Course();
                course.setCourseId(res.getInt("course_id"));
                course.setCode(res.getString("code"));
                course.setTitle(res.getString("title"));
                course.setCredits(res.getInt("credits"));
                result.add(course);
            }
        }
        catch(SQLException e){
            e.printStackTrace();
        }
        return result;
    }

    public boolean update(Course course){
        String qry="UPDATE courses SET code=?, title=?, credits=? WHERE course_id=?";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setString(1, course.getCode());
            ps.setString(2, course.getTitle());
            ps.setInt(3, course.getCredits());
            ps.setInt(4, course.getCourseId());
            return (ps.executeUpdate()>0);
        }
        catch(Exception e){
            e.printStackTrace();
            return false;
        }
    }
}
