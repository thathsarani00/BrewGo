package com.brewgo.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.brewgo.databinding.ActivityRiderTrackingBinding;
import com.brewgo.model.TrackingLocation;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.auth.FirebaseAuth;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiderTrackingActivity extends AppCompatActivity {

    private ActivityRiderTrackingBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private int orderId;
    private static final int LOCATION_PERMISSION_REQUEST = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRiderTrackingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getIntExtra("order_id", -1);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) return;
                android.location.Location loc = locationResult.getLastLocation();
                if (loc != null) {
                    sendLocationToServer(loc.getLatitude(), loc.getLongitude());
                }
            }
        };

        binding.btnStartTracking.setOnClickListener(v -> startLocationUpdates());
        binding.btnStopTracking.setOnClickListener(v -> stopLocationUpdates());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10_000)
                .setMinUpdateIntervalMillis(5_000)
                .build();

        fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper());
        binding.tvStatus.setText("Tracking active...");
    }

    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback);
        binding.tvStatus.setText("Tracking stopped");
    }

    private void sendLocationToServer(double lat, double lng) {
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    ApiService api = ApiClient.getInstance(tokenResult.getToken()).create(ApiService.class);
                    TrackingLocation location = new TrackingLocation(orderId, lat, lng);
                    api.updateRiderLocation(orderId, location).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            // location sent
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            // silent retry on next interval
                        }
                    });
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
    }
}
