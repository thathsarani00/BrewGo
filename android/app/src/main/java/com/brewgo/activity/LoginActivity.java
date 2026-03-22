package com.brewgo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.brewgo.R;
import com.brewgo.databinding.ActivityLoginBinding;
import com.brewgo.model.User;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        binding.btnLogin.setOnClickListener(v -> loginUser());

        binding.tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        binding.tvForgotPassword.setOnClickListener(v -> forgotPassword());
    }

    private void forgotPassword() {
        String email = binding.etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Enter your email first", Toast.LENGTH_SHORT).show();
            binding.etEmail.requestFocus();
            return;
        }
        binding.progressBar.setVisibility(View.VISIBLE);
        mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Password reset email sent. Check your inbox.", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void loginUser() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    syncUserAndOpenMain();
                })
                .addOnFailureListener(e -> {
                    FirebaseUser currentUser = mAuth.getCurrentUser();
                    if (currentUser != null) {
                        syncUserAndOpenMain();
                        return;
                    }

                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnLogin.setEnabled(true);
                    showErrorDialog("Login Failed", getFriendlyError(e.getMessage()));
                });
    }

    /**
     * Calls the backend login API to upsert the user record and saves
     * the returned DB user-id + profile into SharedPreferences so that
     * downstream screens (checkout, payment, etc.) have valid user data.
     */
    private void syncUserAndOpenMain() {
        FirebaseUser fbUser = mAuth.getCurrentUser();
        if (fbUser == null) { openMain(); return; }

        fbUser.getIdToken(true).addOnSuccessListener(tokenResult -> {
            String token = tokenResult.getToken();
            String name = fbUser.getDisplayName();
            if (TextUtils.isEmpty(name) && fbUser.getEmail() != null) {
                name = fbUser.getEmail().split("@")[0];
            }
            User loginUser = new User(fbUser.getUid(),
                    name,
                    fbUser.getEmail(),
                    null, "CUSTOMER");

            ApiService api = ApiClient.getInstance(token).create(ApiService.class);
            api.login(loginUser).enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        User u = response.body();
                        SharedPrefManager.getInstance(LoginActivity.this)
                                .saveUser(String.valueOf(u.getId()),
                                        u.getName(), u.getEmail(),
                                        u.getPhone(), u.getRole());
                    }
                    showSuccessDialog();
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    showSuccessDialog();
                }
            });
        }).addOnFailureListener(e -> showSuccessDialog());
    }

    private void showSuccessDialog() {
        binding.progressBar.setVisibility(View.GONE);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_custom, null);

        FrameLayout iconFrame = dialogView.findViewById(R.id.iconFrame);
        ImageView icon = dialogView.findViewById(R.id.ivDialogIcon);
        TextView title = dialogView.findViewById(R.id.tvDialogTitle);
        TextView message = dialogView.findViewById(R.id.tvDialogMessage);
        TextView button = dialogView.findViewById(R.id.btnDialogPositive);

        iconFrame.setBackgroundResource(R.drawable.bg_dialog_icon_success);
        icon.setImageResource(R.drawable.ic_check_circle);
        title.setText("Login Successful");
        message.setText("Welcome back! You are now logged in.");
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
            startActivity(new Intent(this, MainActivity.class));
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
        if (firebaseMsg == null) return "Something went wrong. Please try again.";
        if (firebaseMsg.contains("no user record") || firebaseMsg.contains("USER_NOT_FOUND"))
            return "No account found with this email. Please register first.";
        if (firebaseMsg.contains("password is invalid") || firebaseMsg.contains("INVALID_PASSWORD"))
            return "Incorrect password. Please try again.";
        if (firebaseMsg.contains("INVALID_LOGIN_CREDENTIALS"))
            return "Invalid email or password. Please check and try again.";
        if (firebaseMsg.contains("badly formatted"))
            return "Please enter a valid email address.";
        if (firebaseMsg.contains("blocked") || firebaseMsg.contains("TOO_MANY_ATTEMPTS"))
            return "Too many failed attempts. Please try again later.";
        if (firebaseMsg.contains("network"))
            return "No internet connection. Please check your network.";
        return firebaseMsg;
    }

    private void openMain() {
        binding.progressBar.setVisibility(View.GONE);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
