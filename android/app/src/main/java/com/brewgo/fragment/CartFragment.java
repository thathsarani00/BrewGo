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
import com.brewgo.activity.CheckoutActivity;
import com.brewgo.adapter.CartAdapter;
import com.brewgo.database.CartDao;
import com.brewgo.databinding.FragmentCartBinding;
import com.brewgo.model.CartItem;
import java.util.List;

public class CartFragment extends Fragment {

    private FragmentCartBinding binding;
    private CartDao cartDao;
    private CartAdapter adapter;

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
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
