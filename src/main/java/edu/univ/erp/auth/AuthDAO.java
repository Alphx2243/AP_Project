package edu.univ.erp.auth;

import edu.univ.erp.db.DBUtil;
import edu.univ.erp.domain.AuthUser;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthDAO {

    public AuthUser findByUsername(String username) {
        String qry = "SELECT user_id, username, role, password_hash FROM users_auth WHERE username=?";
        try (Connection c = DBUtil.getAuthConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setString(1, username);
            try (ResultSet res = ps.executeQuery()) {
                if (res.next()) {
                    return (new AuthUser(res.getInt("user_id"), res.getString("username"), res.getString("role"),
                            res.getString("password_hash")));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public AuthUser findById(int userId) {
        String qry = "SELECT user_id, username, role, password_hash FROM users_auth WHERE user_id=?";
        try (Connection c = DBUtil.getAuthConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, userId);
            try (ResultSet res = ps.executeQuery()) {
                if (res.next()) {
                    return (new AuthUser(res.getInt("user_id"), res.getString("username"), res.getString("role"),
                            res.getString("password_hash")));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public java.util.List<AuthUser> findAll() {
        java.util.List<AuthUser> users = new java.util.ArrayList<>();
        String qry = "SELECT user_id, username, role, password_hash FROM users_auth";
        try (Connection c = DBUtil.getAuthConnection();
                PreparedStatement ps = c.prepareStatement(qry);
                ResultSet res = ps.executeQuery()) {
            while (res.next()) {
                users.add(new AuthUser(res.getInt("user_id"), res.getString("username"), res.getString("role"),
                        res.getString("password_hash")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    public int createUserReturnId(String username, String role, String passwordHash) {
        String qry = "INSERT INTO users_auth(username, role, password_hash) VALUES(?, ?, ?)";
        try (Connection c = DBUtil.getAuthConnection();
                PreparedStatement ps = c.prepareStatement(qry, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, role);
            ps.setString(3, passwordHash);
            int changed = ps.executeUpdate();
            if (changed == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int userid = keys.getInt(1);
                    return userid;
                }
            }
            return -1;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean createUser(String username, String role, String passwordHash) {
        return (createUserReturnId(username, role, passwordHash) > 0);
    }

    public boolean deleteById(int userId) {
        String qry = "DELETE FROM users_auth WHERE user_id=?";
        try (Connection c = DBUtil.getAuthConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setInt(1, userId);
            int r = ps.executeUpdate();
            return (r > 0);
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean updatePassword(int userId, String passwordHash) {
        String qry = "UPDATE users_auth SET password_hash=? WHERE user_id=?";
        try (Connection c = DBUtil.getAuthConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateRole(int userId, String role) {
        String qry = "UPDATE users_auth SET role=? WHERE user_id=?";
        try (Connection c = DBUtil.getAuthConnection(); PreparedStatement ps = c.prepareStatement(qry)) {
            ps.setString(1, role);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
