package edu.univ.erp.dao;

import edu.univ.erp.db.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SettingsDAO {

    public boolean isMaintenanceOn(){
        String sql="SELECT `value` FROM settings WHERE `key`='maintenance'";
        try(Connection c=DBUtil.getERPConnection();PreparedStatement ps=c.prepareStatement(sql);ResultSet rs=ps.executeQuery()){
            if(rs.next()) return (("true").equalsIgnoreCase(rs.getString("value")));
        } 
        catch(Exception e){
            e.printStackTrace();
        }
        return false;
    }

    public boolean setMaintenance(boolean on){
        String sql="INSERT INTO settings(`key`,`value`) VALUES('maintenance',?) ON DUPLICATE KEY UPDATE `value`=?";
        try(Connection c=DBUtil.getERPConnection();
            PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,(on ? "true":"false"));
            ps.setString(2,(on ? "true":"false"));
            ps.executeUpdate();
            return true;
        } 
        catch(Exception e){
            e.printStackTrace();
            return false;
        }
    }
    
}