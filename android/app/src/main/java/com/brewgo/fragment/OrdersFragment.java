package com.brewgo.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.brewgo.activity.OrderStatusActivity;
import com.brewgo.adapter.OrderAdapter;
import com.brewgo.databinding.FragmentOrdersBinding;
import com.brewgo.model.Order;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        loadOrders();
    }

    private void loadOrders() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.layoutEmpty.setVisibility(View.GONE);
        binding.rvOrders.setVisibility(View.GONE);

        String userId = SharedPrefManager.getInstance(requireContext()).getUserId();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            binding.progressBar.setVisibility(View.GONE);
            showEmpty();
            return;
        }

        FirebaseAuth.getInstance().getCurrentUser().getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    ApiService api = ApiClient.getInstance(tokenResult.getToken()).create(ApiService.class);
                    api.getUserOrders(userId).enqueue(new Callback<List<Order>>() {
                        @Override
                        public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                            binding.progressBar.setVisibility(View.GONE);
                            if (response.isSuccessful() && response.body() != null) {
                                showOrders(response.body());
                            } else {
                                showEmpty();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Order>> call, Throwable t) {
                            binding.progressBar.setVisibility(View.GONE);
                            showEmpty();
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    showEmpty();
                });
    }

    private void showOrders(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            showEmpty();
            return;
        }
        binding.layoutEmpty.setVisibility(View.GONE);
        binding.rvOrders.setVisibility(View.VISIBLE);
        binding.tvOrderCount.setText(orders.size() + (orders.size() == 1 ? " order" : " orders"));
        binding.rvOrders.setAdapter(new OrderAdapter(orders, order -> {
            Intent intent = new Intent(getContext(), OrderStatusActivity.class);
            intent.putExtra("order_id", order.getId());
            startActivity(intent);
        }));
    }

    private void showEmpty() {
        binding.layoutEmpty.setVisibility(View.VISIBLE);
        binding.rvOrders.setVisibility(View.GONE);
        binding.tvOrderCount.setText("");
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOrders();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
