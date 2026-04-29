package com.example.cashman;

public class weekly {
    private  String week1;
    private String description;
    private String monday;
    private String tuesday;
    private String wednesday;
    private String thursday;
    private String friday;

    public weekly(){
        this.week1 ="";
        this.description ="";
        this.monday ="";
        this.tuesday ="";
        this.wednesday ="";
        this.thursday ="";
        this.friday ="";

    }
    public weekly (String week1,String description,String monday,String tuesday,String wednesday,String thursday,String friday){
        this.week1 = week1;
        this.description = description;
        this.monday =monday;
        this.tuesday =tuesday;
        this.wednesday = wednesday;
        this.thursday =thursday;
        this.friday =friday;
    }

    public String getWeek1() {
        return week1;
    }

    public void setWeek1(String week1) {
        this.week1 = week1;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMonday() {
        return monday;
    }

    public void setMonday(String monday) {
        this.monday = monday;
    }

    public String getTuesday() {
        return tuesday;
    }

    public void setTuesday(String tuesday) {
        this.tuesday = tuesday;
    }

    public String getWednesday() {
        return wednesday;
    }

    public void setWednesday(String wednesday) {
        this.wednesday = wednesday;
    }

    public String getThursday() {
        return thursday;
    }

    public void setThursday(String thursday) {
        this.thursday = thursday;
    }

    public String getFriday() {
        return friday;
    }

    public void setFriday(String friday) {
        this.friday = friday;
    }
}
