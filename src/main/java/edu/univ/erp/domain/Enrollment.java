package edu.univ.erp.domain;

import java.sql.Timestamp;

public class Enrollment{

    private int enrollmentId;
    private int studentId;
    private int sectionId;
    private String status;
    private Timestamp enrolledOn;

    public int getEnrollmentId(){
        return enrollmentId;
    }
    public void setEnrollmentId(int enrollmentId){
        this.enrollmentId = enrollmentId;
    }

    public int getStudentId(){
        return studentId;
    }
    public void setStudentId(int studentId){
        this.studentId = studentId;
    }

    public int getSectionId(){
        return sectionId;
    }
    public void setSectionId(int sectionId){
        this.sectionId = sectionId;
    }

    public String getStatus(){
        return status;
    }
    public void setStatus(String status){
        this.status = status;
    }
    
    public Timestamp getEnrolledOn(){
        return enrolledOn;
    }
    public void setEnrolledOn(Timestamp enrolledOn){
        this.enrolledOn = enrolledOn;
    }

}
