package com.brewgo.fragment;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.brewgo.R;
import com.brewgo.activity.CheckoutActivity;
import com.brewgo.adapter.CartAdapter;
import com.brewgo.database.CartDao;
import com.brewgo.databinding.FragmentCartBinding;
import com.brewgo.model.CartItem;
import java.util.List;

public class CartFragment extends Fragment implements SensorEventListener {

    private FragmentCartBinding binding;
    private CartDao cartDao;
    private CartAdapter adapter;
    private SensorManager sensorManager;
    private Sensor proximitySensor;
    private boolean isNear = false;
    private long nearStartTime = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ----- Proximity Sensor: Cover phone to clear cart -----
        sensorManager = (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);

        cartDao = new CartDao(requireContext());
        binding.rvCart.setLayoutManager(new LinearLayoutManager(getContext()));

        loadCart();

        binding.btnCheckout.setOnClickListener(v -> {
            if (cartDao.getAll().isEmpty()) return;
            startActivity(new Intent(getContext(), CheckoutActivity.class));
        });
    }

    private void loadCart() {
        List<CartItem> items = cartDao.getAll();

        if (items.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvCart.setVisibility(View.GONE);
            binding.layoutCheckout.setVisibility(View.GONE);
            binding.tvItemCount.setText("0 items");
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvCart.setVisibility(View.VISIBLE);
            binding.layoutCheckout.setVisibility(View.VISIBLE);
            binding.tvItemCount.setText(items.size() + (items.size() == 1 ? " item" : " items"));
        }

        double total = 0;
        for (CartItem item : items) {
            total += item.getPrice() * item.getQuantity();
        }
        binding.tvSubtotal.setText(String.format("LKR %.2f", total));
        binding.tvTotal.setText(String.format("LKR %.2f", total));

        adapter = new CartAdapter(items,
                item -> { cartDao.removeItem(item.getProductId()); loadCart(); },
                item -> { cartDao.addOrUpdate(item); loadCart(); }
        );
        binding.rvCart.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
        if (proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    // ── Proximity Sensor: cover phone for 2 seconds to clear cart ──
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_PROXIMITY) return;
        float distance = event.values[0];
        boolean near = distance < proximitySensor.getMaximumRange();

        if (near && !isNear) {
            // Hand just came close
            nearStartTime = System.currentTimeMillis();
            isNear = true;
        } else if (!near && isNear) {
            // Hand moved away — check if held for 2+ seconds
            long duration = System.currentTimeMillis() - nearStartTime;
            isNear = false;
            if (duration >= 2000 && cartDao != null && !cartDao.getAll().isEmpty()) {
                // Vibrate and show confirmation
                Vibrator vib;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    VibratorManager vm = (VibratorManager) requireContext().getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                    vib = vm.getDefaultVibrator();
                } else {
                    vib = (Vibrator) requireContext().getSystemService("vibrator");
                }
                if (vib != null) vib.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE));

                new AlertDialog.Builder(requireContext())
                        .setTitle("\uD83D\uDDD1\uFE0F Clear Cart")
                        .setMessage("You covered the sensor for 2 seconds.\nDo you want to clear your cart?")
                        .setPositiveButton("Clear", (d, w) -> {
                            cartDao.clearCart();
                            loadCart();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // no-op
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
