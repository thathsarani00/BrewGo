package com.brewgo.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.brewgo.R;
import com.brewgo.database.CartDao;
import com.brewgo.databinding.ActivityCheckoutBinding;
import com.brewgo.model.CartItem;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ActivityCheckoutBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private CartDao cartDao;
    private GoogleMap mMap;
    private boolean isDelivery = true;
    private boolean mapMovedByUser = false;
    private static final int LOCATION_PERMISSION_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        cartDao = new CartDao(this);

        setupTabs();
        setupPaymentSelection();
        loadOrderSummary();

        binding.btnDetectLocation.setOnClickListener(v -> detectLocation());
        binding.btnProceed.setOnClickListener(v -> proceedToPayment());
        binding.btnBack.setOnClickListener(v -> finish());

        // Initialize the map
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapCheckout);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Apply coffee-themed style
        try {
            mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));
        } catch (Exception ignored) {}

        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.getUiSettings().setMapToolbarEnabled(false);
        mMap.getUiSettings().setZoomControlsEnabled(false);

        // Default to Colombo, Sri Lanka
        LatLng defaultLoc = new LatLng(6.9271, 79.8612);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 14f));

        // When user drags the map (pin stays centered), reverse-geocode on idle
        mMap.setOnCameraIdleListener(() -> {
            LatLng center = mMap.getCameraPosition().target;
            reverseGeocodeMapCenter(center.latitude, center.longitude);
        });

        // Try to move to current location immediately
        moveMapToCurrentLocation();
    }

    private void moveMapToCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null && mMap != null) {
                LatLng pos = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 16f));
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void reverseGeocodeMapCenter(double lat, double lng) {
        if (!Geocoder.isPresent()) return;
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address addr = addresses.get(0);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i <= addr.getMaxAddressLineIndex(); i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(addr.getAddressLine(i));
                    }
                    String readable = sb.toString();
                    runOnUiThread(() -> binding.etAddress.setText(readable));
                }
            } catch (IOException ignored) {}
        }).start();
    }

    // ── Tabs ──────────────────────────────────────────────────────────────────

    private void setupTabs() {
        selectDeliveryTab();

        binding.tabDelivery.setOnClickListener(v -> selectDeliveryTab());
        binding.tabPickup.setOnClickListener(v -> selectPickupTab());
    }

    private void selectDeliveryTab() {
        isDelivery = true;
        binding.tabDelivery.setBackgroundResource(R.drawable.bg_tab_selected);
        binding.tabDelivery.setTextColor(getColor(R.color.textOnDark));
        binding.tabPickup.setBackgroundResource(R.drawable.bg_tab_unselected);
        binding.tabPickup.setTextColor(getColor(R.color.textSecondary));
        binding.layoutAddress.setVisibility(View.VISIBLE);
        binding.layoutPickupInfo.setVisibility(View.GONE);
        binding.layoutDeliveryFee.setVisibility(View.VISIBLE);
    }

    private void selectPickupTab() {
        isDelivery = false;
        binding.tabPickup.setBackgroundResource(R.drawable.bg_tab_selected);
        binding.tabPickup.setTextColor(getColor(R.color.textOnDark));
        binding.tabDelivery.setBackgroundResource(R.drawable.bg_tab_unselected);
        binding.tabDelivery.setTextColor(getColor(R.color.textSecondary));
        binding.layoutAddress.setVisibility(View.GONE);
        binding.layoutPickupInfo.setVisibility(View.VISIBLE);
        binding.layoutDeliveryFee.setVisibility(View.GONE);
    }

    // ── Payment Selection ─────────────────────────────────────────────────────

    private void setupPaymentSelection() {
        // Default: COD selected
        selectCod();

        binding.layoutPayCard.setOnClickListener(v -> selectCard());
        binding.layoutPayCod.setOnClickListener(v -> selectCod());
    }

    private void selectCard() {
        binding.rbCard.setChecked(true);
        binding.rbCod.setChecked(false);
        binding.layoutPayCard.setBackgroundResource(R.drawable.bg_payment_option_selected);
        binding.layoutPayCod.setBackgroundResource(R.drawable.bg_payment_option);
    }

    private void selectCod() {
        binding.rbCod.setChecked(true);
        binding.rbCard.setChecked(false);
        binding.layoutPayCod.setBackgroundResource(R.drawable.bg_payment_option_selected);
        binding.layoutPayCard.setBackgroundResource(R.drawable.bg_payment_option);
    }

    // ── Order Summary ─────────────────────────────────────────────────────────

    private void loadOrderSummary() {
        List<CartItem> items = cartDao.getAll();
        double subtotal = 0;

        binding.layoutCartItems.removeAllViews();

        for (CartItem item : items) {
            double itemTotal = item.getPrice() * item.getQuantity();
            subtotal += itemTotal;

            View row = LayoutInflater.from(this)
                    .inflate(R.layout.item_checkout_cart, binding.layoutCartItems, false);

            TextView tvQty = row.findViewById(R.id.tvQty);
            TextView tvName = row.findViewById(R.id.tvName);
            TextView tvItemTotal = row.findViewById(R.id.tvItemTotal);

            tvQty.setText(String.valueOf(item.getQuantity()));
            tvName.setText(item.getProductName());
            tvItemTotal.setText(String.format("LKR %.2f", itemTotal));

            binding.layoutCartItems.addView(row);
        }

        binding.tvItemCount.setText(items.size() + (items.size() == 1 ? " item" : " items"));
        binding.tvSubtotal.setText(String.format("LKR %.2f", subtotal));
        binding.tvTotal.setText(String.format("LKR %.2f", subtotal));
    }

    // ── Location ──────────────────────────────────────────────────────────────

    private void detectLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        Toast.makeText(this, "Detecting location…", Toast.LENGTH_SHORT).show();

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                reverseGeocode(location.getLatitude(), location.getLongitude());
                // Also move the map to current location
                if (mMap != null) {
                    LatLng pos = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 16f));
                }
            } else {
                Toast.makeText(this, "Could not detect location. Please enter manually.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void reverseGeocode(double lat, double lng) {
        if (!Geocoder.isPresent()) {
            binding.etAddress.setText(lat + ", " + lng);
            return;
        }

        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address addr = addresses.get(0);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i <= addr.getMaxAddressLineIndex(); i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(addr.getAddressLine(i));
                    }
                    String readable = sb.toString();
                    runOnUiThread(() -> binding.etAddress.setText(readable));
                } else {
                    runOnUiThread(() -> binding.etAddress.setText(lat + ", " + lng));
                }
            } catch (IOException e) {
                runOnUiThread(() -> binding.etAddress.setText(lat + ", " + lng));
            }
        }).start();
    }

    // ── Proceed ───────────────────────────────────────────────────────────────

    private void proceedToPayment() {
        String address = binding.etAddress.getText() != null
                ? binding.etAddress.getText().toString().trim() : "";

        if (isDelivery && address.isEmpty()) {
            Toast.makeText(this, "Please enter a delivery address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!binding.rbCard.isChecked() && !binding.rbCod.isChecked()) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return;
        }

        String paymentMethod = binding.rbCard.isChecked() ? "PAYHERE" : "COD";

        Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra("delivery_type", isDelivery ? "DELIVERY" : "PICKUP");
        intent.putExtra("delivery_address", address);
        intent.putExtra("payment_method", paymentMethod);
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST &&
                grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            detectLocation();
        }
    }
}
