package edu.univ.erp.domain;

public class SectionGradingComponent{
    private int sid;
    private String comp;
    private double wt;
    public int getSectionId(){return sid;}
    public void setComponent(String comp){this.comp=comp;}
    public String getComponent(){return comp;}
    public double getWeight(){return wt;}
    public void setSectionId(int sid){this.sid=sid;}
    public void setWeight(double wt){this.wt=wt;}
}
