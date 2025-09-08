package ir.gh.traveling2;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MapActivity extends AppCompatActivity {
    private static final String TAG = "MapActivity";
    MapView mapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osm_prefs", Context.MODE_PRIVATE));
        setContentView(R.layout.activity_map);

        mapView = findViewById(R.id.map);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        // نمونه: پاریس
        GeoPoint p = new GeoPoint(48.8566, 2.3522);
        Marker m = new Marker(mapView);
        m.setPosition(p);
        m.setTitle("Paris Trip");
        mapView.getOverlays().add(m);
        mapView.getController().setZoom(12.0);
        mapView.getController().setCenter(p);

        Log.d(TAG, "Map initialized with a sample marker");
    }
}
