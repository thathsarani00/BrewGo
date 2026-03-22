package com.brewgo.activity;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.brewgo.R;
import com.brewgo.database.CartDao;
import com.brewgo.databinding.ActivityProductDetailBinding;
import com.brewgo.model.CartItem;
import com.brewgo.model.Product;
import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private Product product;
    private CartDao cartDao;
    private int quantity = 1;
    private int selectedSize = 1; // 0=Small, 1=Medium, 2=Large
    private static final double[] SIZE_MULTIPLIER = {0.8, 1.0, 1.3};

    public static final String EXTRA_PRODUCT = "extra_product";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            product = getIntent().getSerializableExtra(EXTRA_PRODUCT, Product.class);
        } else {
            @SuppressWarnings("deprecation")
            Product p = (Product) getIntent().getSerializableExtra(EXTRA_PRODUCT);
            product = p;
        }
        cartDao = new CartDao(this);

        if (product == null) {
            finish();
            return;
        }

        // Fill product info
        binding.tvProductName.setText(product.getName());
        binding.tvProductDescription.setText(product.getDescription());
        updatePrice();

        Glide.with(this)
                .load(product.getImageUrl())
                .placeholder(R.drawable.ic_coffee_placeholder)
                .into(binding.ivProductImage);

        // Quantity controls
        binding.btnIncreaseQty.setOnClickListener(v -> {
            quantity++;
            binding.tvQuantity.setText(String.valueOf(quantity));
            updatePrice();
        });

        binding.btnDecreaseQty.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                binding.tvQuantity.setText(String.valueOf(quantity));
                updatePrice();
            }
        });

        // Size selector
        binding.chipSmall.setOnClickListener(v -> selectSize(0));
        binding.chipMedium.setOnClickListener(v -> selectSize(1));
        binding.chipLarge.setOnClickListener(v -> selectSize(2));

        // Add to cart
        binding.btnAddToCart.setOnClickListener(v -> addToCart());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void selectSize(int size) {
        selectedSize = size;
        TextView[] chips = {binding.chipSmall, binding.chipMedium, binding.chipLarge};
        for (int i = 0; i < chips.length; i++) {
            if (i == size) {
                chips[i].setBackgroundResource(R.drawable.bg_size_chip_selected);
                chips[i].setTextColor(0xFFFFFFFF);
                chips[i].setTypeface(chips[i].getTypeface(), android.graphics.Typeface.BOLD);
            } else {
                chips[i].setBackgroundResource(R.drawable.bg_size_chip);
                chips[i].setTextColor(getColor(R.color.textSecondary));
                chips[i].setTypeface(chips[i].getTypeface(), android.graphics.Typeface.NORMAL);
            }
        }
        updatePrice();
    }

    private void updatePrice() {
        double unitPrice = product.getPrice() * SIZE_MULTIPLIER[selectedSize];
        double total = unitPrice * quantity;
        binding.tvProductPrice.setText(String.format("LKR %.2f", total));
    }

    private void addToCart() {
        double unitPrice = product.getPrice() * SIZE_MULTIPLIER[selectedSize];
        String[] sizeLabels = {"Small", "Medium", "Large"};
        String itemName = product.getName() + " (" + sizeLabels[selectedSize] + ")";

        CartItem item = new CartItem(
                product.getId(),
                itemName,
                unitPrice,
                quantity,
                product.getImageUrl()
        );
        cartDao.addOrUpdate(item);

        // Beautiful Snackbar instead of Toast
        Snackbar snackbar = Snackbar.make(binding.getRoot(),
                "  " + product.getName() + " added to cart", Snackbar.LENGTH_SHORT);
        View snackView = snackbar.getView();
        snackView.setBackgroundResource(R.drawable.bg_snackbar);
        snackbar.setTextColor(0xFFF5E6D3);
        snackbar.show();
    }
}
