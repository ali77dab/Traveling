package ir.gh.traveling2;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddTripActivity extends AppCompatActivity {

    private static final String TAG = "AddTripActivity";

    EditText etDestination, etStartDate, etEndDate, etBudget, etNotes;
    CheckBox cbReminder;
    Button btnSave;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private ActivityResultLauncher<String> requestPermissionLauncher;

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.US);
    // اگر ورودی شما فرمت دیگری است این الگو را با ورودی‌ها هماهنگ کنید.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trip);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etDestination = findViewById(R.id.etDestination);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etBudget = findViewById(R.id.etBudget);
        etNotes = findViewById(R.id.etNotes);
        cbReminder = findViewById(R.id.cbReminder);
        btnSave = findViewById(R.id.btnSave);

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    Log.d(TAG, "POST_NOTIFICATIONS permission: " + isGranted);
                    Toast.makeText(this,
                            isGranted ? "Notification permission granted" : "Notification permission denied",
                            Toast.LENGTH_SHORT).show();
                }
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
        }

        btnSave.setOnClickListener(v -> {
            String destination = etDestination.getText().toString().trim();
            String startStr = etStartDate.getText().toString().trim();
            String endStr = etEndDate.getText().toString().trim();
            String budget = etBudget.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();
            boolean reminder = cbReminder.isChecked();

            if (destination.isEmpty()) {
                etDestination.setError("مقصد را وارد کنید");
                etDestination.requestFocus();
                return;
            }

            Timestamp startTs = null, endTs = null;
            try {
                if (!startStr.isEmpty()) startTs = new Timestamp(sdf.parse(startStr));
                if (!endStr.isEmpty())   endTs   = new Timestamp(sdf.parse(endStr));
            } catch (ParseException e) {
                Log.e(TAG, "Date parse error", e);
                Toast.makeText(this, "فرمت تاریخ باید yyyy/MM/dd باشد", Toast.LENGTH_LONG).show();
                return;
            }

            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "User not authenticated!", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = currentUser.getUid();

            Map<String, Object> trip = new HashMap<>();
            trip.put("destination", destination);
            trip.put("startDate", startTs);
            trip.put("endDate", endTs);
            trip.put("budget", budget);
            trip.put("notes", notes);
            trip.put("reminder", reminder);

            Log.d(TAG, "Saving trip: " + trip);

            db.collection("users")
                    .document(userId)
                    .collection("trips")
                    .add(trip)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Trip saved successfully!", Toast.LENGTH_SHORT).show();
                        if (reminder) sendNotification(destination);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to save trip", e);
                        Toast.makeText(this, "Failed to save trip: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void sendNotification(String destination) {
        String channelId = "trip_channel";
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "Trip Notifications", NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Trip Reminder")
                .setContentText("Upcoming trip to: " + destination)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        notificationManager.notify(1, builder.build());
    }
}
