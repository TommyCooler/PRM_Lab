package com.prm.openmapvnapplication;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.prm.openmapvnapplication.network.OpenMapApi;

public class MapActivity extends AppCompatActivity {

    private static final int REQ_LOCATION = 1001;
    private static final int REQ_RESOLVE_SETTINGS = 1234;

    private WebView webView;
    private EditText etAddress;
    private Button btnCurrent, btnSearch;

    // Fused Location
    private FusedLocationProviderClient fused;
    private final CancellationTokenSource cts = new CancellationTokenSource();

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Ánh xạ view
        webView = findViewById(R.id.webview_map);
        etAddress = findViewById(R.id.et_address);
        btnCurrent = findViewById(R.id.btn_current);
        btnSearch = findViewById(R.id.btn_search);

        // Cấu hình WebView
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new WebAppBridge(), "AndroidBridge");
        webView.loadUrl("file:///android_asset/map.html");

        // Khởi tạo FusedLocationProviderClient
        fused = LocationServices.getFusedLocationProviderClient(this);

        // Sự kiện nút
        btnCurrent.setOnClickListener(v -> getCurrentLocation());
        btnSearch.setOnClickListener(v -> searchAddress());
    }

    /**
     * Lấy vị trí hiện tại (fresh, high-accuracy) với fallback hợp lý
     */
    private void getCurrentLocation() {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQ_LOCATION
            );
            return;
        }

        // Yêu cầu bật Location settings nếu đang tắt
        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
                .setWaitForAccurateLocation(true)
                .setMinUpdateIntervalMillis(500)
                .setMaxUpdates(1) // chỉ lấy 1 fix
                .build();

        SettingsClient sc = LocationServices.getSettingsClient(this);
        LocationSettingsRequest settingsRequest = new LocationSettingsRequest.Builder()
                .addLocationRequest(req)
                .build();

        sc.checkLocationSettings(settingsRequest)
                .addOnFailureListener(e -> {
                    if (e instanceof ResolvableApiException) {
                        try {
                            ((ResolvableApiException) e).startResolutionForResult(this, REQ_RESOLVE_SETTINGS);
                        } catch (IntentSender.SendIntentException ignored) {
                        }
                    } else {
                        Toast.makeText(this, "Hãy bật GPS/Location", Toast.LENGTH_SHORT).show();
                    }
                });

        // 1) Thử lấy vị trí mới (nhanh & chính xác)
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(loc -> {
                    if (isGood(loc)) {
                        showMarker(loc.getLatitude(), loc.getLongitude(), "Vị trí hiện tại (fresh)");
                    } else {
                        // 2) Không có/không đạt chuẩn -> xin 1 bản cập nhật
                        requestSingleUpdate(req);
                    }
                })
                .addOnFailureListener(err -> requestSingleUpdate(req));
    }

    /**
     * Xin một lần cập nhật vị trí rồi dừng
     */
    private void requestSingleUpdate(LocationRequest req) {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!fineGranted && !coarseGranted) return;

        fused.requestLocationUpdates(req, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                fused.removeLocationUpdates(this);
                Location loc = result.getLastLocation();
                if (isGood(loc)) {
                    showMarker(loc.getLatitude(), loc.getLongitude(), "Vị trí hiện tại (update)");
                } else {
                    fallbackLastKnown();
                }
            }
        }, Looper.getMainLooper());
    }

    /**
     * Fallback cuối cùng: dùng lastLocation nhưng có lọc "allowStale"
     */
    private void fallbackLastKnown() {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!fineGranted && !coarseGranted) return;

        fused.getLastLocation()
                .addOnSuccessListener(loc -> {
                    if (isGood(loc, /*allowStale=*/true)) {
                        showMarker(loc.getLatitude(), loc.getLongitude(), "Vị trí gần nhất (fallback)");
                    } else {
                        Toast.makeText(this, "Không thể lấy vị trí hiện tại", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(err ->
                        Toast.makeText(this, "Lỗi lấy vị trí: " + err.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    /**
     * Lọc chất lượng vị trí: độ tươi + độ chính xác + không mock
     */
    private boolean isGood(Location loc) {
        return isGood(loc, false);
    }

    private boolean isGood(Location loc, boolean allowStale) {
        if (loc == null) return false;
        long ageMs = System.currentTimeMillis() - loc.getTime();
        float acc = loc.hasAccuracy() ? loc.getAccuracy() : Float.MAX_VALUE;
        boolean fresh = allowStale ? (ageMs <= 10 * 60_000) : (ageMs <= 2 * 60_000); // fresh ≤2', fallback ≤10'
        boolean accurate = acc <= 30f; // có thể siết xuống 10m nếu cần
        boolean notMock = !loc.isFromMockProvider();
        return fresh && accurate && notMock;
    }

    /**
     * Gọi API để tìm kiếm địa chỉ
     */
    private void searchAddress() {
        String query = etAddress.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập địa chỉ", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Đang tìm kiếm...", Toast.LENGTH_SHORT).show();

        OpenMapApi.searchAddress(query, new OpenMapApi.Callback() {
            @Override
            public void onSuccess(double lat, double lng, String name) {
                runOnUiThread(() -> showMarker(lat, lng, name));
            }

            @Override
            public void onError(String msg) {
                runOnUiThread(() ->
                        Toast.makeText(MapActivity.this, "Lỗi: " + msg, Toast.LENGTH_SHORT).show());
            }
        });
    }

    /**
     * Hiển thị marker trên bản đồ (gọi hàm JS trong map.html)
     */
    private void showMarker(double lat, double lng, String title) {
        String safeTitle = title.replace("'", "\\'");
        String js = String.format("javascript:addMarkerFromAndroid(%f, %f, '%s')", lat, lng, safeTitle);
        runOnUiThread(() -> webView.evaluateJavascript(js, null));
    }

    /**
     * Xử lý khi người dùng phản hồi quyền truy cập vị trí
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            boolean granted = false;
            for (int r : grantResults) {
                if (r == PackageManager.PERMISSION_GRANTED) { granted = true; break; }
            }
            if (granted) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Không có quyền truy cập vị trí", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Lớp giao tiếp giữa Android và JavaScript trong WebView
     */
    public class WebAppBridge {
        @JavascriptInterface
        public void onMapReady() {
            runOnUiThread(() ->
                    Toast.makeText(MapActivity.this, "Map đã sẵn sàng", Toast.LENGTH_SHORT).show());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Hủy token nếu còn đang chờ getCurrentLocation
        try {
            cts.cancel();
        } catch (Exception ignored) {}
    }
}
