package edu.univ.erp.dao;
import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.FinalGrade;
import java.sql.*;

public class FinalGradeDAO{
    public boolean upsertFinal(int enrollmentId, double finalScore, String letter){
        String sel="SELECT final_id FROM final_grades WHERE enrollment_id=?";
        String ins="INSERT INTO final_grades(enrollment_id, final_score, letter_grade) VALUES(?, ?, ?)";
        String upd="UPDATE final_grades SET final_score=?, letter_grade=?, computed_on=CURRENT_TIMESTAMP WHERE final_id=?";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(sel)){
            ps.setInt(1, enrollmentId);
            try(ResultSet res=ps.executeQuery()){
                if(res.next()){
                    int id=res.getInt("final_id");
                    try(PreparedStatement psu=c.prepareStatement(upd)){
                        psu.setDouble(1, finalScore);
                        psu.setString(2, letter);
                        psu.setInt(3, id);
                        psu.executeUpdate();
                    }
                } 
                else{
                    try(PreparedStatement psi=c.prepareStatement(ins)){
                        psi.setInt(1, enrollmentId);
                        psi.setDouble(2, finalScore);
                        psi.setString(3, letter);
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


    public FinalGrade findByEnrollmentId(int enrollmentId){
        String qry="SELECT final_id, enrollment_id, final_score, letter_grade, computed_on FROM final_grades WHERE enrollment_id=?";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(qry)){
            ps.setInt(1, enrollmentId);
            try(ResultSet res=ps.executeQuery()){
                if(res.next()){
                    FinalGrade fg=new FinalGrade();
                    fg.setFinalId(res.getInt("final_id"));
                    fg.setEnrollmentId(res.getInt("enrollment_id"));
                    double scoreVal=res.getDouble("final_score");
                    if(res.wasNull()){
                        fg.setFinalScore(null);
                    }
                    else{
                        fg.setFinalScore(scoreVal);
                    }
                    fg.setLetterGrade(res.getString("letter_grade"));
                    fg.setComputedOn(res.getTimestamp("computed_on"));
                    return fg;
                }
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }

}
