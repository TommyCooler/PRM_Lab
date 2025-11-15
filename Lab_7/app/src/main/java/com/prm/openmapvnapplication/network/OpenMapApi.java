package com.prm.openmapvnapplication.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Random;

public class OpenMapApi {
    public interface Callback {
        void onSuccess(double lat, double lng, String name);
        void onError(String msg);
    }

    /**
     * Gọi OpenStreetMap Nominatim API để tìm địa chỉ
     */
    public static void searchAddress(String query, Callback callback) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                // Mã hóa query và tạo URL
                String encodedQuery = URLEncoder.encode(query, "UTF-8");
                String apiUrl = "https://nominatim.openstreetmap.org/search?q="
                        + encodedQuery + "&format=json&limit=1";

                URL url = new URL(apiUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("User-Agent", "OpenMapDemo/1.0 (Android)");
                connection.setConnectTimeout(7000);
                connection.setReadTimeout(7000);

                int responseCode = connection.getResponseCode();
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONArray array = new JSONArray(response.toString());
                    if (array.length() > 0) {
                        JSONObject obj = array.getJSONObject(0);
                        double lat = obj.getDouble("lat");
                        double lon = obj.getDouble("lon");
                        String displayName = obj.optString("display_name", query);

                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onSuccess(lat, lon, displayName));
                    } else {
                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onError("Không tìm thấy địa chỉ phù hợp"));
                    }

                } else {
                    new Handler(Looper.getMainLooper()).post(() ->
                            callback.onError("Lỗi phản hồi: " + responseCode));
                }

            } catch (Exception e) {
                Log.e("OpenMapApi", "Error: ", e);
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError("Lỗi kết nối API: " + e.getMessage()));
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }
}

