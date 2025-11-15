package com.prm.fpt;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextUsername;
    private EditText editTextPassword;
    private Button buttonLogin;
    private Button buttonRegister;
    private DatabaseHelper databaseHelper;
    private SQLiteDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_layout);
        editTextUsername = findViewById(R.id.log_username);
        editTextPassword = findViewById(R.id.log_password);
        buttonLogin = findViewById(R.id.login);
        buttonRegister = findViewById(R.id.signin);
        databaseHelper = new DatabaseHelper(this);
        database = databaseHelper.getWritableDatabase();
        buttonRegister.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignupActivity.class);
            startActivity(intent);
        });
        buttonLogin.setOnClickListener(v -> {
            String email = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            } else {
                String selectionQuery = "SELECT * FROM Tbl_user WHERE Email = ? AND pass = ?";
                String[] selectionArgs = new String[]{email, password};
                Cursor cursor = database.rawQuery(selectionQuery, selectionArgs);

                if (cursor.getCount() > 0) {
                    Toast.makeText(MainActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "Sai thông tin đăng nhập", Toast.LENGTH_SHORT).show();
                }
                cursor.close();
            }
        });
        buttonRegister.setEnabled(true);
        SimpleTextWatcher textWatcher = new SimpleTextWatcher();
        editTextUsername.addTextChangedListener(textWatcher);
        editTextPassword.addTextChangedListener(textWatcher);
    }

    private class SimpleTextWatcher implements android.text.TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            boolean isUsernamePopulated = !editTextUsername.getText().toString().trim().isEmpty();
            boolean isPasswordPopulated = !editTextPassword.getText().toString().trim().isEmpty();
            buttonLogin.setEnabled(isUsernamePopulated && isPasswordPopulated);
        }

        @Override
        public void afterTextChanged(android.text.Editable s) {
        }
    }
}