package com.brewgo.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.brewgo.databinding.ActivityProfileBinding;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPrefManager prefs = SharedPrefManager.getInstance(this);
        String name = prefs.getUserName();
        binding.tvName.setText(name);
        binding.tvEmail.setText(prefs.getUserEmail());
        binding.tvPhone.setText(prefs.getUserPhone());

        // Show user initials in avatar
        if (name != null && !name.isEmpty()) {
            String[] parts = name.trim().split("\\s+");
            String initials = parts.length >= 2
                    ? ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase()
                    : ("" + parts[0].charAt(0)).toUpperCase();
            binding.tvInitials.setText(initials);
            binding.tvInitials.setVisibility(View.VISIBLE);
        }

        binding.btnCallShop.setOnClickListener(v -> callShop());

        binding.btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            SharedPrefManager.getInstance(this).clear();
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        });

        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void callShop() {
        Intent intent = new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:" + getString(com.brewgo.R.string.shop_phone)));
        startActivity(intent);
    }
}
