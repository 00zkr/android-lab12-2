package com.example.lab13;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {
    private static final String SHOW_URL = "http://10.0.2.2/localisation/showPositions.php";

    private GoogleMap map;
    private TextView status;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        status = findViewById(R.id.mapStatus);
        requestQueue = Volley.newRequestQueue(this);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        status.setText("Map ready: loading saved positions");
        setUpMap();
    }

    private void setUpMap() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                SHOW_URL,
                null,
                response -> {
                    try {
                        JSONArray positions = response.getJSONArray("positions");
                        map.clear();
                        for (int i = 0; i < positions.length(); i++) {
                            JSONObject position = positions.getJSONObject(i);
                            addMarker(position.getDouble("latitude"), position.getDouble("longitude"), "Saved position " + (i + 1));
                        }
                        status.setText("Loaded " + positions.length() + " positions from PHP service");
                    } catch (Exception exception) {
                        showFallbackMarkers("JSON response could not be read");
                    }
                },
                error -> showFallbackMarkers("Server unavailable: showing demo positions")
        );
        requestQueue.add(request);
    }

    private void showFallbackMarkers(String message) {
        map.clear();
        addMarker(33.5731, -7.5898, "Casablanca demo");
        addMarker(34.0209, -6.8416, "Rabat demo");
        status.setText(message);
    }

    private void addMarker(double lat, double lon, String title) {
        LatLng position = new LatLng(lat, lon);
        map.addMarker(new MarkerOptions().position(position).title(title));
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 6f));
    }
}
