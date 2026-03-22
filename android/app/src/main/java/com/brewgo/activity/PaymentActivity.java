package com.brewgo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.brewgo.R;
import com.brewgo.databinding.ActivityPaymentBinding;
import com.brewgo.database.CartDao;
import com.brewgo.model.CartItem;
import com.brewgo.model.Order;
import com.brewgo.model.OrderItem;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.brewgo.util.Constants;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentActivity extends AppCompatActivity {

    private static final int PAYHERE_REQUEST_CODE = 1001;

    private ActivityPaymentBinding binding;
    private CartDao cartDao;
    private String deliveryType;
    private String deliveryAddress;
    private String selectedPayment; // "COD" or "PAYHERE"

    // Kept after order creation so PayHere flow can use them
    private int    pendingOrderId;
    private double pendingOrderTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartDao = new CartDao(this);
        deliveryType    = getIntent().getStringExtra("delivery_type");
        deliveryAddress = getIntent().getStringExtra("delivery_address");
        String preselected = getIntent().getStringExtra("payment_method");

        setupOrderSummary();
        setupPaymentSelection(preselected);

        binding.btnConfirm.setOnClickListener(v -> onConfirmClicked());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    // ── UI setup ──────────────────────────────────────────────────────────────

    private void setupOrderSummary() {
        // Delivery type
        boolean isDelivery = "DELIVERY".equalsIgnoreCase(deliveryType);
        binding.tvDeliveryType.setText(isDelivery ? "Delivery" : "Pickup");
        binding.ivDeliveryIcon.setImageResource(
                isDelivery ? R.drawable.ic_delivery : R.drawable.ic_pickup);

        if (isDelivery && deliveryAddress != null && !deliveryAddress.isEmpty()) {
            binding.tvAddress.setVisibility(View.VISIBLE);
            binding.tvAddress.setText(deliveryAddress);
        } else {
            binding.tvAddress.setVisibility(View.GONE);
        }

        // Cart items & total
        List<CartItem> cartItems = cartDao.getAll();
        double total = 0;

        binding.layoutOrderItems.removeAllViews();

        for (CartItem c : cartItems) {
            double itemTotal = c.getPrice() * c.getQuantity();
            total += itemTotal;

            View row = LayoutInflater.from(this)
                    .inflate(R.layout.item_checkout_cart, binding.layoutOrderItems, false);

            TextView tvQty = row.findViewById(R.id.tvQty);
            TextView tvName = row.findViewById(R.id.tvName);
            TextView tvItemTotal = row.findViewById(R.id.tvItemTotal);

            tvQty.setText(String.valueOf(c.getQuantity()));
            tvName.setText(c.getProductName());
            tvItemTotal.setText(String.format("LKR %.2f", itemTotal));

            binding.layoutOrderItems.addView(row);
        }

        binding.tvItemCount.setText(cartItems.size() + (cartItems.size() == 1 ? " item" : " items"));

        String formatted = String.format("LKR %.2f", total);
        binding.tvTotal.setText(formatted);
        binding.tvTotalBottom.setText(formatted);
    }

    private void setupPaymentSelection(String preselected) {
        // Pre-select from checkout if passed
        if ("PAYHERE".equalsIgnoreCase(preselected)) {
            selectPayHere();
        } else {
            selectCod();
        }

        binding.btnCod.setOnClickListener(v -> selectCod());
        binding.btnPayHere.setOnClickListener(v -> selectPayHere());
    }

    private void selectCod() {
        selectedPayment = "COD";
        binding.rbCod.setChecked(true);
        binding.rbPayHere.setChecked(false);
        binding.btnCod.setBackgroundResource(R.drawable.bg_payment_option_selected);
        binding.btnPayHere.setBackgroundResource(R.drawable.bg_payment_option);
        binding.btnConfirm.setText("Confirm & Place Order");
    }

    private void selectPayHere() {
        selectedPayment = "PAYHERE";
        binding.rbCod.setChecked(false);
        binding.rbPayHere.setChecked(true);
        binding.btnCod.setBackgroundResource(R.drawable.bg_payment_option);
        binding.btnPayHere.setBackgroundResource(R.drawable.bg_payment_option_selected);
        binding.btnConfirm.setText("Pay Now");
    }

    private void onConfirmClicked() {
        if (selectedPayment == null) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean usePayHere = "PAYHERE".equals(selectedPayment);
        String method = usePayHere ? Constants.PAYMENT_PAYHERE : Constants.PAYMENT_COD;
        placeOrder(method, usePayHere);
    }

    // ── Order placement ───────────────────────────────────────────────────────

    /**
     * Creates the order on the backend.
     * If {@code usePayHere} is true, after the order is created it fetches a hash
     * and launches the PayHere SDK; on success it navigates to OrderStatusActivity.
     * If false (COD), it navigates immediately after the order is created.
     */
    private void placeOrder(String paymentMethod, boolean usePayHere) {
        List<CartItem> cartItems = cartDao.getAll();
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            setLoading(false);
            Toast.makeText(this, "Please log in again to place an order.", Toast.LENGTH_LONG).show();
            return;
        }

        FirebaseAuth.getInstance().getCurrentUser().getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    String token  = tokenResult.getToken();

                    List<OrderItem> items = new ArrayList<>();
                    double total = 0;
                    for (CartItem c : cartItems) {
                        items.add(new OrderItem(c.getProductId(), c.getQuantity(), c.getPrice()));
                        total += c.getPrice() * c.getQuantity();
                    }
                    pendingOrderTotal = total;

                    // Pass null userId – backend resolves from Firebase token
                    Order order = new Order(null, total, paymentMethod, deliveryType, deliveryAddress, items);
                    ApiService api = ApiClient.getInstance(token).create(ApiService.class);

                    api.placeOrder(order).enqueue(new Callback<Order>() {
                        @Override
                        public void onResponse(Call<Order> call, Response<Order> response) {
                            setLoading(false);
                            if (response.isSuccessful() && response.body() != null) {
                                pendingOrderId = response.body().getId();
                                cartDao.clearCart();
                                if (usePayHere) {
                                    fetchHashAndLaunchPayHere(token);
                                } else {
                                    openOrderStatus(pendingOrderId);
                                }
                            } else {
                                String errorMsg = "Order failed. Please try again.";
                                try {
                                    if (response.errorBody() != null) {
                                        String errBody = response.errorBody().string();
                                        org.json.JSONObject errJson = new org.json.JSONObject(errBody);
                                        if (errJson.has("error")) {
                                            errorMsg = errJson.getString("error");
                                        }
                                    }
                                } catch (Exception ignored) {}
                                Toast.makeText(PaymentActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Order> call, Throwable t) {
                            setLoading(false);
                            Toast.makeText(PaymentActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Auth error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // ── PayHere flow ──────────────────────────────────────────────────────────

    private void fetchHashAndLaunchPayHere(String token) {
        setLoading(true);

        Map<String, Object> hashBody = new HashMap<>();
        hashBody.put("orderId",  pendingOrderId);
        hashBody.put("amount",   pendingOrderTotal);
        hashBody.put("currency", "LKR");

        ApiService api = ApiClient.getInstance(token).create(ApiService.class);
        api.getPayHereHash(hashBody).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, String> data = response.body();
                    launchPayHere(
                            data.get("merchantId"),
                            data.get("hash"),
                            data.get("formattedAmount"),
                            data.get("currency"));
                } else {
                    Toast.makeText(PaymentActivity.this,
                            "Could not initialise PayHere. Try COD.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                setLoading(false);
                Toast.makeText(PaymentActivity.this,
                        "Network error fetching hash: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void launchPayHere(String merchantId, String hash, String formattedAmount, String currency) {
        SharedPrefManager prefs = SharedPrefManager.getInstance(this);

        Intent intent = new Intent(this, PayHereWebActivity.class);
        intent.putExtra(PayHereWebActivity.EXTRA_MERCHANT_ID, merchantId);
        intent.putExtra(PayHereWebActivity.EXTRA_HASH,        hash);
        intent.putExtra(PayHereWebActivity.EXTRA_ORDER_ID,    String.valueOf(pendingOrderId));
        intent.putExtra(PayHereWebActivity.EXTRA_AMOUNT,      formattedAmount);
        intent.putExtra(PayHereWebActivity.EXTRA_CURRENCY,    currency != null ? currency : "LKR");
        intent.putExtra(PayHereWebActivity.EXTRA_NOTIFY_URL,  Constants.BASE_URL + "api/payhere/notify");
        intent.putExtra(PayHereWebActivity.EXTRA_FIRST_NAME,  extractFirstName(prefs.getUserName()));
        intent.putExtra(PayHereWebActivity.EXTRA_LAST_NAME,   extractLastName(prefs.getUserName()));
        intent.putExtra(PayHereWebActivity.EXTRA_EMAIL,       prefs.getUserEmail() != null ? prefs.getUserEmail() : "");
        intent.putExtra(PayHereWebActivity.EXTRA_PHONE,       prefs.getUserPhone() != null ? prefs.getUserPhone() : "");
        intent.putExtra(PayHereWebActivity.EXTRA_ADDRESS,     deliveryAddress != null ? deliveryAddress : "");
        startActivityForResult(intent, PAYHERE_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PAYHERE_REQUEST_CODE) return;

        if (resultCode == RESULT_OK) {
            // Mark payment as PAID on the backend (the PayHere server-to-server
            // notify callback may not reach us when using a private IP)
            markPaymentPaid(pendingOrderId);
            Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show();
            openOrderStatus(pendingOrderId);
        } else {
            Toast.makeText(this, "Payment cancelled or failed. You can retry or use COD.", Toast.LENGTH_LONG).show();
        }
    }

    private void markPaymentPaid(int orderId) {
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    String token = tokenResult.getToken();
                    ApiService api = ApiClient.getInstance(token).create(ApiService.class);

                    Map<String, String> body = new HashMap<>();
                    body.put("paymentStatus", "PAID");

                    api.updatePaymentStatus(orderId, body).enqueue(new Callback<Map<String, Object>>() {
                        @Override
                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> resp) {
                            // Also update order status to CONFIRMED
                            Map<String, String> orderBody = new HashMap<>();
                            orderBody.put("orderStatus", "CONFIRMED");
                            orderBody.put("paymentStatus", "PAID");

                            ApiService api2 = ApiClient.getInstance(token).create(ApiService.class);
                            api2.updateOrder(orderId, orderBody).enqueue(new Callback<Order>() {
                                @Override public void onResponse(Call<Order> c, Response<Order> r) {}
                                @Override public void onFailure(Call<Order> c, Throwable t) {}
                            });
                        }
                        @Override
                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
                    });
                });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void openOrderStatus(int orderId) {
        Intent intent = new Intent(this, OrderStatusActivity.class);
        intent.putExtra("order_id", orderId);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnCod.setEnabled(!loading);
        binding.btnPayHere.setEnabled(!loading);
        binding.btnConfirm.setEnabled(!loading);
        binding.btnConfirm.setAlpha(loading ? 0.5f : 1f);
    }

    private static String extractFirstName(String fullName) {
        if (fullName == null || fullName.isEmpty()) return "";
        int space = fullName.indexOf(' ');
        return space > 0 ? fullName.substring(0, space) : fullName;
    }

    private static String extractLastName(String fullName) {
        if (fullName == null || fullName.isEmpty()) return "";
        int space = fullName.indexOf(' ');
        return space > 0 ? fullName.substring(space + 1) : "";
    }
}

