package com.example.lab13;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_LOCATION = 100;
    private static final String INSERT_URL = "http://10.0.2.2/localisation/createPosition.php";

    private TextView tvLat;
    private TextView tvLon;
    private TextView tvStatus;
    private RequestQueue requestQueue;
    private LocationManager locationManager;
    private double latitude = 33.5731;
    private double longitude = -7.5898;

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            updatePosition(location.getLatitude(), location.getLongitude(), "Live GPS update");
            addPosition(latitude, longitude);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLat = findViewById(R.id.tvLat);
        tvLon = findViewById(R.id.tvLon);
        tvStatus = findViewById(R.id.tvStatus);
        requestQueue = Volley.newRequestQueue(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        findViewById(R.id.btnMap).setOnClickListener(v -> startActivity(new Intent(this, MapsActivity.class)));
        findViewById(R.id.btnDemo).setOnClickListener(v -> {
            updatePosition(33.5731, -7.5898, "Demo Casablanca position ready");
            addPosition(latitude, longitude);
        });

        updatePosition(latitude, longitude, "Waiting for GPS updates");
        askLocationPermissionAndStart();
    }

    private void askLocationPermissionAndStart() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.READ_PHONE_STATE},
                    REQUEST_LOCATION
            );
        } else {
            startGpsUpdates();
        }
    }

    private void startGpsUpdates() {
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 60000, 150, locationListener);
            Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (lastLocation != null) {
                updatePosition(lastLocation.getLatitude(), lastLocation.getLongitude(), "Last GPS position loaded");
            }
        } catch (SecurityException exception) {
            tvStatus.setText("Location permission is required");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startGpsUpdates();
        } else {
            tvStatus.setText("Permission denied: demo position remains available");
        }
    }

    private void updatePosition(double lat, double lon, String status) {
        latitude = lat;
        longitude = lon;
        tvLat.setText("Latitude: " + latitude);
        tvLon.setText("Longitude: " + longitude);
        tvStatus.setText(status);
    }

    private void addPosition(final double lat, final double lon) {
        tvStatus.setText("Sending position to PHP service...");
        StringRequest request = new StringRequest(
                Request.Method.POST,
                INSERT_URL,
                response -> tvStatus.setText("Server response: " + response),
                error -> tvStatus.setText("Server unavailable, latest payload is still visible")
        ) {
            @Override
            protected Map<String, String> getParams() {
                HashMap<String, String> params = new HashMap<>();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                params.put("latitude", String.valueOf(lat));
                params.put("longitude", String.valueOf(lon));
                params.put("date", sdf.format(new Date()));
                params.put("imei", getDeviceIdentifier());
                return params;
            }
        };
        requestQueue.add(request);
    }

    private String getDeviceIdentifier() {
        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (androidId == null || androidId.length() < 6) {
            return "UNKNOWN_DEVICE";
        }
        return androidId;
    }
}
