package edu.univ.erp.domain;

import java.sql.Timestamp;

public class FinalGrade{
    private int finalId;
    private int enrollmentId;
    private Double finalScore;
    private String letterGrade;
    private Timestamp computedOn;

    public int getFinalId(){
        return finalId;
    }
    public void setFinalId(int finalId){
        this.finalId=finalId;
    }
    
    public int getEnrollmentId(){
        return enrollmentId;
    }
    public void setEnrollmentId(int enrollmentId){
        this.enrollmentId=enrollmentId;
    }

    public Double getFinalScore(){
        return finalScore;
    }
    public void setFinalScore(Double finalScore){
        this.finalScore=finalScore;
    }

    public String getLetterGrade(){
        return letterGrade;
    }
    public void setLetterGrade(String letterGrade){
        this.letterGrade=letterGrade;
    }

    public Timestamp getComputedOn(){
        return computedOn;
    }
    public void setComputedOn(Timestamp computedOn){
        this.computedOn=computedOn;
    }
}
