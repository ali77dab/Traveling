package ir.gh.traveling2;

import com.google.firebase.Timestamp;

public class Trip {
    public String destination;
    public Object startDate; // Timestamp یا String
    public Object endDate;   // Timestamp یا String
    public String budget;
    public String notes;
    public boolean reminder;

    public Trip() {}

    public Trip(String destination, Object startDate, Object endDate,
                String budget, String notes, boolean reminder) {
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
        this.notes = notes;
        this.reminder = reminder;
    }
}
