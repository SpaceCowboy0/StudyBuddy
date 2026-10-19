package com.example.studybuddy;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StudySession {

    private int id;
    private final String subject;
    private final String date;
    private final String time;
    private final String location;
    private final boolean joined;

    public StudySession(int id, String subject, String date, String time, String location, boolean joined) {
        this.id = id;
        this.subject = subject;
        this.date = date;
        this.time = time;
        this.location = location;
        this.joined = joined;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSubject() { return subject; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getLocation() { return location; }
    public boolean isJoined() { return joined; }

    public long getStartMillis() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        try {
            Date d = format.parse(date + " " + time);
            return d != null ? d.getTime() : 0;
        } catch (ParseException e) {
            return 0;
        }
    }
}
