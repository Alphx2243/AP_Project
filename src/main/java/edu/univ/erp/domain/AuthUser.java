package edu.univ.erp.domain;

public class AuthUser{
    private int userId;
    private String username;
    private String role;
    private String passwordHash;

    public AuthUser(int userId, String username, String role, String passwordHash){
        this.userId=userId;
        this.username=username;
        this.role=role;
        this.passwordHash=passwordHash;
   }

    public int getUserId(){
        return userId;
    }
    public String getUsername(){
        return username;
    }
    public String getRole(){
        return role;
    }
    public String getPasswordHash(){
        return passwordHash;
    }

    public boolean isAdmin(){
        return ("ADMIN".equalsIgnoreCase(role));
    }
    public boolean isInstructor(){
        return ("INSTRUCTOR".equalsIgnoreCase(role));
    }
    public boolean isStudent(){
        return ("STUDENT".equalsIgnoreCase(role));
    }
}
