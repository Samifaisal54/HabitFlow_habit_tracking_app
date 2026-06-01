package com.example.habitflow;

import java.io.Serializable;

public class Habit implements Serializable {
    private String id;
    private String name;
    private String reminderTime; // Format "HH:mm"
    private boolean completed;
    private int streak;
    private String lastCompletedDate; // Format "yyyy-MM-dd"

    public Habit() {
        // Default constructor required for Firebase
    }

    public Habit(String id, String name, String reminderTime) {
        this.id = id;
        this.name = name;
        this.reminderTime = reminderTime;
        this.completed = false;
        this.streak = 0;
        this.lastCompletedDate = "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getReminderTime() { return reminderTime; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public String getLastCompletedDate() { return lastCompletedDate; }
    public void setLastCompletedDate(String lastCompletedDate) { this.lastCompletedDate = lastCompletedDate; }
}
