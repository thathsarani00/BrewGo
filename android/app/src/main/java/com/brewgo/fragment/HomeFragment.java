package com.brewgo.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.brewgo.activity.ProductDetailActivity;
import com.brewgo.adapter.CategoryAdapter;
import com.brewgo.adapter.ProductAdapter;
import com.brewgo.databinding.FragmentHomeBinding;
import com.brewgo.model.Category;
import com.brewgo.model.Product;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Personalized greeting
        String name = SharedPrefManager.getInstance(requireContext()).getUserName();
        if (name != null && !name.isEmpty()) {
            binding.tvGreeting.setText("Hi, " + name);
        }

        binding.rvCategories.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        // 3-column grid to match the mockup
        binding.rvProducts.setLayoutManager(new GridLayoutManager(getContext(), 3));

        loadData();

        binding.swipeRefresh.setOnRefreshListener(() -> {
            loadData();
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    private void loadData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Please log in to view products", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        user.getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    ApiService api = ApiClient.getInstance(tokenResult.getToken()).create(ApiService.class);

                    // load categories
                    api.getCategories().enqueue(new Callback<List<Category>>() {
                        @Override
                        public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                binding.rvCategories.setAdapter(
                                        new CategoryAdapter(response.body(), categoryId -> filterProducts(categoryId)));
                            } else if (getContext() != null) {
                                Toast.makeText(getContext(), "Categories error: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Category>> call, Throwable t) {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Could not load categories", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                    // load all products
                    api.getProducts(null).enqueue(new Callback<List<Product>>() {
                        @Override
                        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                setProductAdapter(response.body());
                            } else if (getContext() != null) {
                                Toast.makeText(getContext(), "Products error: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Product>> call, Throwable t) {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Could not load products: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Authentication failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void filterProducts(int categoryId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        user.getIdToken(false)
                .addOnSuccessListener(tokenResult -> {
                    ApiService api = ApiClient.getInstance(tokenResult.getToken()).create(ApiService.class);
                    api.getProducts(categoryId).enqueue(new Callback<List<Product>>() {
                        @Override
                        public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                setProductAdapter(response.body());
                            } else if (getContext() != null) {
                                Toast.makeText(getContext(), "Filter error: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Product>> call, Throwable t) {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Could not filter products", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                });
    }

    private void setProductAdapter(List<Product> products) {
        binding.rvProducts.setAdapter(new ProductAdapter(products, product -> {
            Intent intent = new Intent(getContext(), ProductDetailActivity.class);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT, product);
            startActivity(intent);
        }));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
