package com.brewgo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.brewgo.R;
import com.brewgo.databinding.ActivityOrderStatusBinding;
import com.brewgo.model.Order;
import com.brewgo.model.OrderItem;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.google.firebase.auth.FirebaseAuth;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.Locale;

public class OrderStatusActivity extends AppCompatActivity {

    private ActivityOrderStatusBinding binding;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderStatusBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getIntExtra("order_id", -1);
        binding.tvOrderId.setText("#" + orderId);

        loadOrderStatus();

        binding.btnTrackDelivery.setOnClickListener(v -> {
            Intent intent = new Intent(this, DeliveryTrackingActivity.class);
            intent.putExtra("order_id", orderId);
            startActivity(intent);
        });

        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void loadOrderStatus() {
        binding.progressBar.setVisibility(View.VISIBLE);

        FirebaseAuth.getInstance().getCurrentUser().getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    ApiService api = ApiClient.getInstance(tokenResult.getToken()).create(ApiService.class);
                    api.getOrder(orderId).enqueue(new Callback<Order>() {
                        @Override
                        public void onResponse(Call<Order> call, Response<Order> response) {
                            binding.progressBar.setVisibility(View.GONE);
                            if (response.isSuccessful() && response.body() != null) {
                                Order order = response.body();
                                updateStatusUI(order.getOrderStatus());
                                populateOrderDetails(order);

                                if ("DELIVERY".equals(order.getDeliveryType())) {
                                    binding.btnTrackDelivery.setVisibility(View.VISIBLE);
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<Order> call, Throwable t) {
                            binding.progressBar.setVisibility(View.GONE);
                        }
                    });
                });
    }

    private void populateOrderDetails(Order order) {
        // Delivery type
        String type = order.getDeliveryType();
        binding.tvDeliveryType.setText(type != null ? capitalize(type) : "—");

        // Payment method
        String payment = order.getPaymentMethod();
        binding.tvPaymentMethod.setText(payment != null ? capitalize(payment) : "—");

        // Total
        binding.tvTotalAmount.setText(String.format(Locale.US, "LKR %.2f", order.getTotalAmount()));

        // Order items
        if (order.getItems() != null) {
            binding.layoutOrderItems.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);
            for (OrderItem item : order.getItems()) {
                View row = inflater.inflate(R.layout.item_checkout_cart, binding.layoutOrderItems, false);
                TextView tvQty = row.findViewById(R.id.tvQty);
                TextView tvName = row.findViewById(R.id.tvName);
                TextView tvItemTotal = row.findViewById(R.id.tvItemTotal);

                tvQty.setText(String.valueOf(item.getQuantity()));
                tvName.setText(item.getProductName() != null ? item.getProductName() : "Item #" + item.getProductId());
                tvItemTotal.setText(String.format(Locale.US, "LKR %.2f", item.getSubtotal()));

                binding.layoutOrderItems.addView(row);
            }
        }
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private void updateStatusUI(String status) {
        binding.tvOrderStatus.setText(status != null ? status.replace("_", " ") : "PENDING");

        // Status message
        String message;
        switch (status != null ? status : "") {
            case "PREPARING":
                message = "Your coffee is being prepared";
                break;
            case "READY":
                message = "Your order is ready for pickup";
                break;
            case "OUT_FOR_DELIVERY":
                message = "Your order is on the way";
                break;
            case "COMPLETED":
                message = "Your order has been delivered";
                break;
            case "CANCELLED":
                message = "This order was cancelled";
                break;
            default:
                message = "Your order has been placed";
                break;
        }
        binding.tvStatusMessage.setText(message);

        // Determine which step index we're at
        int step = 0; // PENDING
        if ("PREPARING".equals(status)) step = 1;
        else if ("READY".equals(status)) step = 2;
        else if ("OUT_FOR_DELIVERY".equals(status) || "COMPLETED".equals(status)) step = 3;

        // Step 1: Pending — always active (order was placed)
        setStepState(binding.circlePending, binding.checkPending, binding.numPending,
                binding.tvStepPending, binding.tvStepPendingDesc, binding.linePending,
                step > 0 ? 2 : 1); // completed if past, active if current

        // Step 2: Preparing
        setStepState(binding.circlePreparing, binding.checkPreparing, binding.numPreparing,
                binding.tvStepPreparing, binding.tvStepPreparingDesc, binding.linePreparing,
                step > 1 ? 2 : (step == 1 ? 1 : 0));

        // Step 3: Ready
        setStepState(binding.circleReady, binding.checkReady, binding.numReady,
                binding.tvStepReady, binding.tvStepReadyDesc, binding.lineReady,
                step > 2 ? 2 : (step == 2 ? 1 : 0));

        // Step 4: Completed
        setStepState(binding.circleCompleted, binding.checkCompleted, binding.numCompleted,
                binding.tvStepCompleted, binding.tvStepCompletedDesc, null,
                step == 3 ? 1 : 0);
    }

    /**
     * @param state 0=inactive, 1=active (current), 2=completed
     */
    private void setStepState(View circle, View checkIcon, TextView numText,
                              TextView titleText, TextView descText, View line, int state) {
        if (state == 2) {
            // Completed — green circle, checkmark, bold text
            circle.setBackgroundResource(R.drawable.bg_step_completed);
            checkIcon.setVisibility(View.VISIBLE);
            numText.setVisibility(View.GONE);
            titleText.setTextColor(0xFF1A0A02);
            titleText.setTextSize(14);
            descText.setTextColor(0xFF7A6552);
            if (line != null) line.setBackgroundColor(0xFF2E7D32);
        } else if (state == 1) {
            // Active — dark brown circle, number, bold text
            circle.setBackgroundResource(R.drawable.bg_step_active);
            checkIcon.setVisibility(View.GONE);
            numText.setVisibility(View.VISIBLE);
            numText.setTextColor(0xFFFFFFFF);
            titleText.setTextColor(0xFF1A0A02);
            titleText.setTextSize(14);
            titleText.setTypeface(null, android.graphics.Typeface.BOLD);
            descText.setTextColor(0xFF7A6552);
        } else {
            // Inactive — light circle, muted text
            circle.setBackgroundResource(R.drawable.bg_step_inactive);
            checkIcon.setVisibility(View.GONE);
            numText.setVisibility(View.VISIBLE);
            numText.setTextColor(0xFF7A6552);
            titleText.setTextColor(0xFFB0A090);
            titleText.setTextSize(14);
            descText.setTextColor(0xFFC4B8A8);
        }
    }
}
