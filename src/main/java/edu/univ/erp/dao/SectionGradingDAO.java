package edu.univ.erp.dao;
import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.SectionGradingComponent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class SectionGradingDAO{
    public List<SectionGradingComponent> listBySection(int sid){
        String sql="SELECT section_id, component, weight "+"FROM section_grading_components WHERE section_id=? ORDER BY component";
        List<SectionGradingComponent> list = new ArrayList<>();
        try(Connection c=DBUtil.getERPConnection();
            PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, sid);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    SectionGradingComponent sgc = new SectionGradingComponent();
                    sgc.setSectionId(rs.getInt("section_id"));
                    sgc.setComponent(rs.getString("component"));
                    sgc.setWeight(rs.getDouble("weight"));
                    list.add(sgc);
                }
            }
        } 
        catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }
    public boolean upsertComponent(int sid, String component, double weight){
        String sel="SELECT section_id FROM section_grading_components "+"WHERE section_id=? AND component=?";
        String ins="INSERT INTO section_grading_components(section_id, component, weight) "+"VALUES(?, ?, ?)";
        String upd="UPDATE section_grading_components SET weight=? "+"WHERE section_id=? AND component=?";
        try(Connection c=DBUtil.getERPConnection();
            PreparedStatement ps=c.prepareStatement(sel)){
            ps.setInt(1, sid); ps.setString(2, component);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){
                    try(PreparedStatement psu=c.prepareStatement(upd)){
                        psu.setDouble(1, weight); psu.setInt(2, sid);
                        psu.setString(3, component);
                        psu.executeUpdate();
                    }
                } 
                else{
                    try(PreparedStatement psi = c.prepareStatement(ins)){
                        psi.setInt(1, sid); psi.setString(2, component);
                        psi.setDouble(3, weight);
                        psi.executeUpdate();
                    }
                }
            }
            return true;
        } 
        catch(Exception e){
            e.printStackTrace();return false;
        }
    }
    public boolean replaceScheme(int sid, Map<String, Double> wts){
        String del="DELETE FROM section_grading_components WHERE section_id=?";
        String ins="INSERT INTO section_grading_components(section_id, component, weight) "+"VALUES(?, ?, ?)";
        try(Connection c=DBUtil.getERPConnection()){
            c.setAutoCommit(false);
            try(PreparedStatement psDel = c.prepareStatement(del)){
                psDel.setInt(1, sid); psDel.executeUpdate();
            }
            try(PreparedStatement psIns = c.prepareStatement(ins)){
                for(Map.Entry<String, Double> e : wts.entrySet()){
                    psIns.setInt(1, sid); psIns.setString(2, e.getKey());
                    psIns.setDouble(3, e.getValue()); psIns.addBatch();
                }
                psIns.executeBatch();
            }
            c.commit(); return true;
        } 
        catch(Exception e){
            e.printStackTrace(); return false;
        }
    }
}
