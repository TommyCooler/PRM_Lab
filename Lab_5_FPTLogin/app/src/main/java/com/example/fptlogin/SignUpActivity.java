package com.example.fptlogin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EditText etEmailSign, etPasswordSign, etRePasswordSign;
    private Button btnSignUp, btnBackLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // PHẢI là sign_layout
        setContentView(R.layout.sign_layout);

        // KHÔNG khai báo android:onClick trong XML cho 2 nút dưới.
        db = new DatabaseHelper(this);

        etEmailSign = findViewById(R.id.etEmailSign);
        etPasswordSign = findViewById(R.id.etPasswordSign);
        etRePasswordSign = findViewById(R.id.etRePasswordSign);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnBackLogin = findViewById(R.id.btnBackLogin);

        btnSignUp.setOnClickListener(v -> {
            String email = etEmailSign.getText().toString().trim();
            String pass = etPasswordSign.getText().toString();
            String repass = etRePasswordSign.getText().toString();

            if (email.isEmpty() || pass.isEmpty() || repass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(repass)) {
                Toast.makeText(this, "Mật khẩu nhập lại không khớp", Toast.LENGTH_SHORT).show();
                return;
            }
            if (db.isEmailExists(email)) {
                Toast.makeText(this, "Email đã tồn tại", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                boolean ok = db.insertUser(email, pass, repass);
                if (ok) {
                    Toast.makeText(this, "Đăng ký thành công. Hãy đăng nhập!", Toast.LENGTH_SHORT).show();
                    finish(); // quay về màn đăng nhập
                } else {
                    Toast.makeText(this, "Đăng ký thất bại", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception ex) {
                Toast.makeText(this, "Lỗi: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        btnBackLogin.setOnClickListener(v -> finish());
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}