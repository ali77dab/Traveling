package ir.gh.traveling2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private List<Trip> tripList = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.US);

    public TripAdapter(List<Trip> tripList) {
        if (tripList != null) this.tripList = tripList;
    }

    public TripAdapter() { this.tripList = new ArrayList<>(); }

    public void setTrips(List<Trip> tripList) {
        if (tripList != null) {
            this.tripList = tripList;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = tripList.get(position);

        holder.tvDestination.setText(trip.destination != null ? trip.destination : "-");
        holder.tvDates.setText(formatAnyDate(trip.startDate) + " - " + formatAnyDate(trip.endDate));
        holder.tvBudget.setText("Budget: " + (trip.budget != null ? trip.budget : "-"));
        holder.tvNotes.setText(trip.notes != null ? trip.notes : "");
        holder.tvReminder.setText(trip.reminder ? "Reminder: Yes" : "Reminder: No");
    }

    // متد مقاوم برای نمایش تاریخ حتی اگر Timestamp یا String باشد
    private String formatAnyDate(Object dateObj) {
        if (dateObj == null) return "-";

        if (dateObj instanceof Timestamp) {
            return sdf.format(((Timestamp) dateObj).toDate());
        } else if (dateObj instanceof String) {
            return (String) dateObj;  // فرض می‌کنیم String فرمت مناسب دارد
        } else {
            return "-";
        }
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tvDestination, tvDates, tvBudget, tvNotes, tvReminder;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvBudget = itemView.findViewById(R.id.tvBudget);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            tvReminder = itemView.findViewById(R.id.tvReminder);
        }
    }
}
