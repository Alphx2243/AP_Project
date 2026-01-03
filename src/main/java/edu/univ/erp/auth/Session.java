package edu.univ.erp.auth;

import edu.univ.erp.domain.AuthUser;

public class Session{
    private static AuthUser current;

    public static void setCurrent(AuthUser u){
        current=u;
    }
    public static AuthUser getCurrent(){
        return current;
    }
    public static void clear(){
        current=null;
    }
}
