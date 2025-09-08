package ir.gh.traveling2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";

    private TextView tvTripCount;
    private RecyclerView rvTrips;
    private FloatingActionButton fabAddTrip;
    private ImageButton btnViewMap, btnViewCalendar, btnProfile;

    private TripAdapter tripAdapter;
    private ArrayList<Trip> tripList;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // اتصال ویوها
        tvTripCount = findViewById(R.id.tvTripCount);
        rvTrips = findViewById(R.id.rvTrips);
        fabAddTrip = findViewById(R.id.fabAddTrip);
        btnViewMap = findViewById(R.id.btnViewMap);
        btnViewCalendar = findViewById(R.id.btnViewCalendar);
        btnProfile = findViewById(R.id.btnProfile);

        // Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // RecyclerView
        tripList = new ArrayList<>();
        tripAdapter = new TripAdapter(tripList);
        rvTrips.setLayoutManager(new LinearLayoutManager(this));
        rvTrips.setAdapter(tripAdapter);

        // FloatingActionButton برای افزودن سفر
        fabAddTrip.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AddTripActivity.class)));

        // دکمه‌های پایین صفحه
        btnViewMap.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, MapActivity.class)));

        btnViewCalendar.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, CalendarActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrips();
    }

    private void loadTrips() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.w(TAG, "User not authenticated");
            return;
        }

        String userId = currentUser.getUid();
        db.collection("users")
                .document(userId)
                .collection("trips")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    tripList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Trip trip = doc.toObject(Trip.class);
                        tripList.add(trip);
                    }
                    tripAdapter.setTrips(tripList);
                    tvTripCount.setText("Number of trips: " + tripList.size());
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to load trips", e));
    }
}
