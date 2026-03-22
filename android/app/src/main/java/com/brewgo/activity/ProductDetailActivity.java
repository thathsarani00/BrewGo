package com.brewgo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.brewgo.database.CartDao;
import com.brewgo.databinding.ActivityProductDetailBinding;
import com.brewgo.model.CartItem;
import com.brewgo.model.Product;
import com.bumptech.glide.Glide;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private Product product;
    private CartDao cartDao;

    public static final String EXTRA_PRODUCT = "extra_product";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        product = (Product) getIntent().getSerializableExtra(EXTRA_PRODUCT);
        cartDao = new CartDao(this);

        if (product == null) {
            finish();
            return;
        }

        binding.tvProductName.setText(product.getName());
        binding.tvProductDescription.setText(product.getDescription());
        binding.tvProductPrice.setText(String.format("LKR %.2f", product.getPrice()));

        Glide.with(this)
                .load(product.getImageUrl())
                .placeholder(com.brewgo.R.drawable.ic_coffee_placeholder)
                .into(binding.ivProductImage);

        binding.btnAddToCart.setOnClickListener(v -> addToCart());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void addToCart() {
        CartItem item = new CartItem(
                product.getId(),
                product.getName(),
                product.getPrice(),
                1,
                product.getImageUrl()
        );
        cartDao.addOrUpdate(item);
        Toast.makeText(this, product.getName() + " added to cart", Toast.LENGTH_SHORT).show();
    }
}
