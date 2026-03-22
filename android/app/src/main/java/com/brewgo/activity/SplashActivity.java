package com.brewgo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.brewgo.R;
import com.brewgo.model.User;
import com.brewgo.network.ApiClient;
import com.brewgo.network.ApiService;
import com.brewgo.util.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(this::proceed, 1500);
    }

    private void proceed() {
        // check if user is already logged in
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            // Sync user data with backend so SharedPrefs has valid userId
            user.getIdToken(false).addOnSuccessListener(tokenResult -> {
                String token = tokenResult.getToken();
                String name = user.getDisplayName();
                if (name == null && user.getEmail() != null) {
                    name = user.getEmail().split("@")[0];
                }
                User loginUser = new User(user.getUid(),
                        name, user.getEmail(), null, "CUSTOMER");

                ApiService api = ApiClient.getInstance(token).create(ApiService.class);
                api.login(loginUser).enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            User u = response.body();
                            SharedPrefManager.getInstance(SplashActivity.this)
                                    .saveUser(String.valueOf(u.getId()),
                                            u.getName(), u.getEmail(),
                                            u.getPhone(), u.getRole());
                        }
                        goToMain();
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        goToMain();
                    }
                });
            }).addOnFailureListener(e -> goToMain());
        } else {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
