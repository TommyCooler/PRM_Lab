package com.prm.fpt;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.prm.fpt.api.ApiResponse;
import com.prm.fpt.api.ApiService;
import com.prm.fpt.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends AppCompatActivity {
    private static final String TAG = "SignupActivity";
    private EditText inputUsername, inputPassword, inputRepassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sign_layout);

        // Sử dụng ID đúng từ layout
        inputUsername = findViewById(R.id.id_sign);
        inputPassword = findViewById(R.id.st_password);
        inputRepassword = findViewById(R.id.end_password);
        Button buttonSignup = findViewById(R.id.b_login); // Cập nhật ID của nút đăng ký
        Button buttonRelogin = findViewById(R.id.Yes_Account); // Thêm nút "Đăng nhập lại"

        // Xử lý sự kiện khi nhấn nút đăng ký
        buttonSignup.setOnClickListener(v -> register());

        // Xử lý sự kiện khi nhấn nút "Đăng nhập lại"
        buttonRelogin.setOnClickListener(v -> {
            // Chuyển sang LoginActivity
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Đóng SignupActivity để tránh quay lại bằng nút back
        });
    }

    private void register() {
        final String username = inputUsername.getText().toString().trim();
        final String password = inputPassword.getText().toString().trim();
        final String repassword = inputRepassword.getText().toString().trim();

        // Kiểm tra thông tin người dùng
        if (username.isEmpty() || password.isEmpty() || repassword.isEmpty()) {
            Toast.makeText(this, "Nhập tất các fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);

        // Gọi API đăng ký
        apiService.register("register", username, password, repassword).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse apiResponse = response.body();
                    String status = apiResponse.getStatus();
                    String message = apiResponse.getMessage();

                    Log.d(TAG, "Response: " + response.body());

                    if (status.equals("success")) {
                        Toast.makeText(SignupActivity.this, message, Toast.LENGTH_SHORT).show();
                        // Sau khi đăng ký thành công, chuyển sang màn hình đăng nhập
                        startActivity(new Intent(SignupActivity.this, LoginActivity.class));
                        finish();
                    } else {
                        Toast.makeText(SignupActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Response error: " + response.message());
                    Toast.makeText(SignupActivity.this, "Response error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Network error: " + t.getMessage());
                Toast.makeText(SignupActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
