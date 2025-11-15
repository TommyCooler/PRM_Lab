package com.example.se182549_lab2_2;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    // 1) Liên kết View
    private TextView tvCount;
    private MaterialButton btnToast, btnCount, btnReset;

    // 7) Trạng thái
    private int count = 0;
    private volatile boolean isCounting = false;

    // 6) Cập nhật UI từ luồng phụ -> Handler về Main Looper
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Thread counterThread;

    private static final String STATE_COUNT = "state_count";
    private static final String STATE_IS_COUNTING = "state_is_counting";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // findViewById đúng id trong layout
        tvCount  = findViewById(R.id.tvCount);
        btnToast = findViewById(R.id.btnToast);
        btnCount = findViewById(R.id.btnCount);
        btnReset = findViewById(R.id.btnReset);

        // Khôi phục trạng thái nếu có
        if (savedInstanceState != null) {
            count = savedInstanceState.getInt(STATE_COUNT, 0);
            isCounting = savedInstanceState.getBoolean(STATE_IS_COUNTING, false);
            tvCount.setText(String.valueOf(count));
            if (isCounting) startCounting(); // tiếp tục đếm sau xoay màn hình
        }

        // 2) Xử lý nút Toast
        btnToast.setOnClickListener(v ->
                Toast.makeText(MainActivity.this, "Hello Toast!", Toast.LENGTH_SHORT).show()
        );

        // 3 & 4) COUNT: toggle start/pause đếm 1s
        btnCount.setOnClickListener(v -> {
            if (!isCounting) {
                startCounting();
            } else {
                stopCounting();
            }
        });

        // 5) RESET: dừng & về 0
        btnReset.setOnClickListener(v -> {
            stopCounting();
            count = 0;
            tvCount.setText("0");
        });
    }

    private void startCounting() {
        if (isCounting) return;
        isCounting = true;

        counterThread = new Thread(() -> {
            try {
                while (isCounting && !Thread.currentThread().isInterrupted()) {
                    Thread.sleep(1000);          // mỗi 1 giây
                    final int newVal = ++count;   // logic đếm ở luồng phụ
                    // 6) Cập nhật UI về luồng chính
                    mainHandler.post(() -> tvCount.setText(String.valueOf(newVal)));
                }
            } catch (InterruptedException ignored) {
                // thread bị ngắt khi dừng/thoát
            }
        }, "CounterThread");
        counterThread.start();
    }

    private void stopCounting() {
        isCounting = false;
        if (counterThread != null) {
            counterThread.interrupt();
            counterThread = null;
        }
    }

    // 7) Lưu/khôi phục trạng thái để không crash khi đổi cấu hình
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_COUNT, count);
        outState.putBoolean(STATE_IS_COUNTING, isCounting);
    }

    @Override
    protected void onDestroy() {
        // Dọn dẹp để tránh rò rỉ/đếm ngầm khi Activity bị hủy
        stopCounting();
        super.onDestroy();
    }
}