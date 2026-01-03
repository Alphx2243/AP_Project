package edu.univ.erp.auth;

import edu.univ.erp.domain.AuthUser;



public class AuthService{

    private final AuthDAO dao=new AuthDAO();

    public AuthUser login(String username, String password) throws Exception{
        AuthUser u=dao.findByUsername(username);
        if(u==null){
            throw new Exception("Incorrect username or password");
        }
        boolean pwdVerified=PasswordUtil.verify(password, u.getPasswordHash());
        if(!pwdVerified){
            throw new Exception("Incorrect username or password");
        }
        return u;
    }

    public boolean registerUser(String username, String role, String plainPassword){
        String hash=PasswordUtil.hash(plainPassword);
        return (dao.createUser(username, role, hash));
    }
}
