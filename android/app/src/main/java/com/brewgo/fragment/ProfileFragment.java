package com.brewgo.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.brewgo.R;
import com.brewgo.activity.LoginActivity;
import com.brewgo.activity.ProfileActivity;
import com.brewgo.databinding.FragmentProfileBinding;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPrefManager prefs = SharedPrefManager.getInstance(requireContext());
        String name = prefs.getUserName();
        binding.tvName.setText(name);
        binding.tvEmail.setText(prefs.getUserEmail());

        // Show user initials in avatar
        if (name != null && !name.isEmpty()) {
            String[] parts = name.trim().split("\\s+");
            String initials = parts.length >= 2
                    ? ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase()
                    : ("" + parts[0].charAt(0)).toUpperCase();
            binding.tvInitials.setText(initials);
            binding.tvInitials.setVisibility(View.VISIBLE);
        }

        binding.btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(getContext(), ProfileActivity.class)));

        binding.btnMyOrders.setOnClickListener(v -> {
            // Navigate to orders tab (index 1 in bottom nav)
            if (getActivity() != null) {
                getActivity().recreate();
            }
        });

        binding.btnCallShop.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + getString(R.string.shop_phone)));
            startActivity(intent);
        });

        binding.btnSettings.setOnClickListener(v ->
                Toast.makeText(getContext(), "Coming soon!", Toast.LENGTH_SHORT).show());

        binding.btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            SharedPrefManager.getInstance(requireContext()).clear();
            startActivity(new Intent(getContext(), LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning from ProfileActivity
        SharedPrefManager prefs = SharedPrefManager.getInstance(requireContext());
        binding.tvName.setText(prefs.getUserName());
        binding.tvEmail.setText(prefs.getUserEmail());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
