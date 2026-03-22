package com.brewgo.activity;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.LinearInterpolator;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.brewgo.R;
import com.brewgo.databinding.ActivityDeliveryTrackingBinding;
import com.brewgo.model.Order;
import com.brewgo.model.TrackingLocation;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.firebase.auth.FirebaseAuth;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.Locale;

public class DeliveryTrackingActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ActivityDeliveryTrackingBinding binding;
    private GoogleMap mMap;
    private Marker riderMarker;
    private Marker destinationMarker;
    private Polyline routeLine;
    private int orderId;
    private LatLng deliveryLatLng;
    private String riderPhone;
    private boolean firstCameraMove = true;

    // poll every 8 seconds
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final long POLL_INTERVAL_MS = 8_000;

    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            fetchRiderLocation();
            handler.postDelayed(this, POLL_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDeliveryTrackingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getIntExtra("order_id", -1);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnContactRider.setOnClickListener(v -> contactRider());

        // Load order details for bottom panel
        loadOrderDetails();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Coffee-themed map style
        try {
            mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));
        } catch (Exception ignored) {}

        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.getUiSettings().setMapToolbarEnabled(false);
        mMap.setPadding(0, 200, 0, 320); // padding for header and bottom panel

        // Start polling once map is ready
        handler.post(pollRunnable);
    }

    private void loadOrderDetails() {
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    ApiService api = ApiClient.getInstance(tokenResult.getToken()).create(ApiService.class);
                    api.getOrder(orderId).enqueue(new Callback<Order>() {
                        @Override
                        public void onResponse(Call<Order> call, Response<Order> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Order order = response.body();
                                binding.tvOrderTotal.setText(
                                        String.format(Locale.US, "LKR %.2f", order.getTotalAmount()));

                                String payment = order.getPaymentMethod();
                                if (payment != null) {
                                    binding.tvPaymentMethod.setText(
                                            payment.equalsIgnoreCase("CASH") ? "Cash on Delivery" :
                                            payment.equalsIgnoreCase("CARD") ? "Card Payment" : payment);
                                }

                                // Parse delivery address to get destination coordinates
                                parseDeliveryDestination(order.getDeliveryAddress());
                            }
                        }

                        @Override
                        public void onFailure(Call<Order> call, Throwable t) {}
                    });
                });
    }

    @SuppressWarnings("deprecation")
    private void parseDeliveryDestination(String address) {
        if (address == null || address.isEmpty()) return;
        // Try to geocode the address for destination marker
        try {
            android.location.Geocoder geocoder = new android.location.Geocoder(this);
            java.util.List<android.location.Address> results = geocoder.getFromLocationName(address, 1);
            if (results != null && !results.isEmpty()) {
                android.location.Address addr = results.get(0);
                deliveryLatLng = new LatLng(addr.getLatitude(), addr.getLongitude());
                if (mMap != null) {
                    placeDestinationMarker();
                }
            }
        } catch (Exception ignored) {}
    }

    private void placeDestinationMarker() {
        if (deliveryLatLng == null || mMap == null) return;
        if (destinationMarker != null) return;

        destinationMarker = mMap.addMarker(new MarkerOptions()
                .position(deliveryLatLng)
                .title("Delivery Address")
                .icon(vectorToBitmap(R.drawable.ic_destination)));
    }

    private void fetchRiderLocation() {
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    ApiService api = ApiClient.getInstance(tokenResult.getToken()).create(ApiService.class);
                    api.getRiderLocation(orderId).enqueue(new Callback<TrackingLocation>() {
                        @Override
                        public void onResponse(Call<TrackingLocation> call, Response<TrackingLocation> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                TrackingLocation loc = response.body();
                                updateRiderInfo(loc);
                                updateRiderMarker(loc);
                                updateDeliveryStatus(loc.getDeliveryStatus());
                            }
                        }

                        @Override
                        public void onFailure(Call<TrackingLocation> call, Throwable t) {}
                    });
                });
    }

    private void updateRiderInfo(TrackingLocation loc) {
        String name = loc.getRiderName();
        if (name != null && !name.isEmpty()) {
            binding.tvRiderName.setText(name);
            // Show rider initial
            binding.tvRiderInitial.setText(String.valueOf(name.charAt(0)).toUpperCase());
            binding.tvRiderInitial.setVisibility(View.VISIBLE);
        }

        // Store rider phone for contact button
        String phone = loc.getRiderPhone();
        if (phone != null && !phone.isEmpty()) {
            riderPhone = phone;
        }

        // Show vehicle number
        String vehicle = loc.getVehicleNumber();
        if (vehicle != null && !vehicle.isEmpty()) {
            binding.tvVehicleNumber.setText(vehicle);
            binding.tvVehicleNumber.setVisibility(View.VISIBLE);
        }
    }

    private void updateDeliveryStatus(String status) {
        if (status == null) return;
        switch (status) {
            case "ASSIGNED":
                binding.tvHeaderTitle.setText("Rider Assigned");
                binding.tvDeliveryStatus.setText("Rider is on the way to pick up");
                break;
            case "PICKED_UP":
                binding.tvHeaderTitle.setText("On the Way");
                binding.tvDeliveryStatus.setText("Rider has your order");
                break;
            case "NEAR":
                binding.tvHeaderTitle.setText("Almost There!");
                binding.tvDeliveryStatus.setText("Rider is nearby");
                break;
            case "DELIVERED":
                binding.tvHeaderTitle.setText("Delivered");
                binding.tvDeliveryStatus.setText("Your order has arrived");
                handler.removeCallbacks(pollRunnable); // stop polling
                break;
            default:
                binding.tvHeaderTitle.setText("On the Way");
                binding.tvDeliveryStatus.setText("Rider is heading to you");
                break;
        }
    }

    private void updateRiderMarker(TrackingLocation location) {
        LatLng newPos = new LatLng(location.getLatitude(), location.getLongitude());

        if (riderMarker == null) {
            // Place rider marker for first time
            riderMarker = mMap.addMarker(new MarkerOptions()
                    .position(newPos)
                    .title("Rider")
                    .icon(vectorToBitmap(R.drawable.ic_rider))
                    .anchor(0.5f, 0.5f)
                    .flat(true));

            // Also place destination if ready
            placeDestinationMarker();

            // Fit both markers in view
            fitMarkersInView(newPos);
        } else {
            // Smooth animate marker to new position
            animateMarker(riderMarker, newPos);
        }

        // Update route line
        drawRouteLine(newPos);

        // Update ETA
        calculateETA(newPos);
    }

    private void animateMarker(Marker marker, LatLng toPosition) {
        LatLng startPos = marker.getPosition();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1500);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            double lat = startPos.latitude + (toPosition.latitude - startPos.latitude) * fraction;
            double lng = startPos.longitude + (toPosition.longitude - startPos.longitude) * fraction;
            marker.setPosition(new LatLng(lat, lng));
        });
        animator.start();

        // Smoothly move camera to follow rider
        mMap.animateCamera(CameraUpdateFactory.newLatLng(toPosition), 1500, null);
    }

    private void fitMarkersInView(LatLng riderPos) {
        if (deliveryLatLng != null) {
            LatLngBounds.Builder builder = new LatLngBounds.Builder();
            builder.include(riderPos);
            builder.include(deliveryLatLng);
            try {
                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 120));
            } catch (Exception e) {
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(riderPos, 14f));
            }
        } else {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(riderPos, 15f));
        }
    }

    private void drawRouteLine(LatLng riderPos) {
        if (deliveryLatLng == null) return;

        // Remove old line
        if (routeLine != null) routeLine.remove();

        routeLine = mMap.addPolyline(new PolylineOptions()
                .add(riderPos, deliveryLatLng)
                .width(6f)
                .color(0xFFD4843A) // accent orange
                .geodesic(true));
    }

    private void calculateETA(LatLng riderPos) {
        if (deliveryLatLng == null) return;

        float[] results = new float[1];
        Location.distanceBetween(
                riderPos.latitude, riderPos.longitude,
                deliveryLatLng.latitude, deliveryLatLng.longitude,
                results);

        float distanceKm = results[0] / 1000f;
        // Assume average speed ~25 km/h in city traffic
        int etaMinutes = Math.max(1, Math.round((distanceKm / 25f) * 60f));

        binding.etaCard.setVisibility(View.VISIBLE);
        binding.tvEtaMinutes.setText(String.valueOf(etaMinutes));
    }

    private void contactRider() {
        String phone = riderPhone != null ? riderPhone : getString(R.string.shop_phone);
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
        startActivity(intent);
    }

    private BitmapDescriptor vectorToBitmap(int vectorResId) {
        Drawable drawable = ContextCompat.getDrawable(this, vectorResId);
        if (drawable == null) return BitmapDescriptorFactory.defaultMarker();
        int w = drawable.getIntrinsicWidth() * 2;
        int h = drawable.getIntrinsicHeight() * 2;
        drawable.setBounds(0, 0, w, h);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mMap != null) {
            handler.post(pollRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(pollRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(pollRunnable);
    }
}
