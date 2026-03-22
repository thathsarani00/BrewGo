package com.brewgo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.brewgo.R;
import com.brewgo.databinding.ActivityRegisterBinding;
import com.brewgo.model.User;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        binding.btnRegister.setOnClickListener(v -> registerUser());
        binding.tvLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name    = binding.etName.getText().toString().trim();
        String email   = binding.etEmail.getText().toString().trim();
        String phone   = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(phone) || TextUtils.isEmpty(password)) {
            showErrorDialog("Missing Fields", "Please fill in all fields to create your account.");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnRegister.setEnabled(false);

        // create firebase account first, then save to backend
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) return;

                    // Set display name on Firebase profile
                    UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name).build();
                    firebaseUser.updateProfile(profileUpdate);

                    firebaseUser.getIdToken(true).addOnSuccessListener(tokenResult -> {
                        String token = tokenResult.getToken();
                        User user = new User(firebaseUser.getUid(), name, email, phone, "CUSTOMER");

                        ApiService api = ApiClient.getInstance(token).create(ApiService.class);
                        api.register(user).enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                binding.progressBar.setVisibility(View.GONE);
                                if (response.isSuccessful()) {
                                    // Sync user with backend login API to get DB user_id
                                    api.login(user).enqueue(new Callback<User>() {
                                        @Override
                                        public void onResponse(Call<User> c, Response<User> r) {
                                            if (r.isSuccessful() && r.body() != null) {
                                                User u = r.body();
                                                SharedPrefManager.getInstance(RegisterActivity.this)
                                                        .saveUser(String.valueOf(u.getId()),
                                                                u.getName(), u.getEmail(),
                                                                u.getPhone(), u.getRole());
                                            }
                                            showSuccessDialog();
                                        }

                                        @Override
                                        public void onFailure(Call<User> c, Throwable t2) {
                                            showSuccessDialog();
                                        }
                                    });
                                } else {
                                    binding.btnRegister.setEnabled(true);
                                    showErrorDialog("Registration Failed",
                                            "Could not complete registration. Please try again.");
                                }
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                binding.progressBar.setVisibility(View.GONE);
                                binding.btnRegister.setEnabled(true);
                                showErrorDialog("Connection Error",
                                        "Could not reach the server. Please check your internet connection and try again.");
                            }
                        });
                    });
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnRegister.setEnabled(true);
                    showErrorDialog("Registration Failed", getFriendlyError(e.getMessage()));
                });
    }

    private void showSuccessDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_custom, null);

        FrameLayout iconFrame = dialogView.findViewById(R.id.iconFrame);
        ImageView icon = dialogView.findViewById(R.id.ivDialogIcon);
        TextView title = dialogView.findViewById(R.id.tvDialogTitle);
        TextView message = dialogView.findViewById(R.id.tvDialogMessage);
        TextView button = dialogView.findViewById(R.id.btnDialogPositive);

        iconFrame.setBackgroundResource(R.drawable.bg_dialog_icon_success);
        icon.setImageResource(R.drawable.ic_check_circle);
        title.setText("Account Created");
        message.setText("Your account has been created successfully! Welcome to BrewGo.");
        button.setText("Continue");

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        button.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            finish();
        });
        dialog.show();
    }

    private void showErrorDialog(String titleText, String messageText) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_custom, null);

        FrameLayout iconFrame = dialogView.findViewById(R.id.iconFrame);
        ImageView icon = dialogView.findViewById(R.id.ivDialogIcon);
        TextView title = dialogView.findViewById(R.id.tvDialogTitle);
        TextView message = dialogView.findViewById(R.id.tvDialogMessage);
        TextView button = dialogView.findViewById(R.id.btnDialogPositive);

        iconFrame.setBackgroundResource(R.drawable.bg_dialog_icon_error);
        icon.setImageResource(R.drawable.ic_error_circle);
        title.setText(titleText);
        message.setText(messageText);
        button.setText("Try Again");
        button.setBackgroundResource(R.drawable.bg_dialog_button_outline);
        button.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        button.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private String getFriendlyError(String firebaseMsg) {
        if (firebaseMsg == null) return "An unknown error occurred.";
        if (firebaseMsg.contains("EMAIL_EXISTS") || firebaseMsg.contains("already in use"))
            return "This email is already registered. Try logging in instead.";
        if (firebaseMsg.contains("WEAK_PASSWORD") || firebaseMsg.contains("6 characters"))
            return "Password is too weak. Please use at least 6 characters.";
        if (firebaseMsg.contains("INVALID_EMAIL") || firebaseMsg.contains("badly formatted"))
            return "Please enter a valid email address.";
        if (firebaseMsg.contains("NETWORK") || firebaseMsg.contains("network"))
            return "Network error. Please check your internet connection.";
        return firebaseMsg;
    }
}
