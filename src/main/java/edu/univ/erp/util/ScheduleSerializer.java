package edu.univ.erp.util;

import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class ScheduleSerializer{

    public static class Meeting{
        public final String day;
        public final Time start;
        public final Time end;
        public final String room;

        public Meeting(String day, Time start, Time end, String room){
            this.day=day;
            this.start=start;
            this.end=end;
            this.room=((room==null) ? "":room);
        }
    }

    public static String serialize(List<Meeting> meetings){
        if(meetings==null || meetings.isEmpty()){
            return null;
        }
        StringBuilder sb=new StringBuilder();
        boolean first=true;
        for(Meeting m:meetings){
            if(!first){
                sb.append(';');
            } 
            else{
                first=false;
            }
            sb.append(m.day).append('|')
              .append(m.start.toString()).append('-').append(m.end.toString())
              .append('|').append(m.room.replace("|"," ").replace(";"," "));
        }
        return (sb.toString());
    }

    public static List<Meeting> deserialize(String s){
        List<Meeting> out=new ArrayList<>();
        if(s==null || s.trim().isEmpty()){
            return out;
        }
        String[] parts=s.split(";");
        for(String p:parts){
            String[] pieces=p.split("\\|", -1); 
            if(pieces.length < 2) continue;
            String day=pieces[0];
            String times=pieces[1];
            String room=pieces.length >= 3 ? pieces[2] : "";
            String[] t=times.split("-", 2);
            try{
                Time start=Time.valueOf(t[0]);
                Time end=Time.valueOf(t[1]);
                out.add(new Meeting(day, start, end, room));
            }
            catch(Exception ex){
                
            }
        }
        return out;
    }
}
