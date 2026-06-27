package com.example.farmermarket;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class FcmNotificationsSender {

    String userFcmToken;
    String title;
    String body;
    Context mContext;

    private final String postUrl = "https://fcm.googleapis.com/fcm/send";
    // IMPORTANT: This requires the Legacy FCM Server Key. 
    // In production, this should be handled by a backend server (Cloud Functions).
    private final String fcmServerKey = "YOUR_LEGACY_SERVER_KEY_HERE";

    public FcmNotificationsSender(String userFcmToken, String title, String body, Context mContext) {
        this.userFcmToken = userFcmToken;
        this.title = title;
        this.body = body;
        this.mContext = mContext;
    }

    public void SendNotifications() {
        if (fcmServerKey.equals("YOUR_LEGACY_SERVER_KEY_HERE")) {
            android.util.Log.e("NotificationError", "FCM Server Key is not set! Please replace 'YOUR_LEGACY_SERVER_KEY_HERE' in FcmNotificationsSender.java");
            return;
        }
        RequestQueue requestQueue = Volley.newRequestQueue(mContext);
        JSONObject mainObj = new JSONObject();
        try {
            mainObj.put("to", userFcmToken);
            JSONObject notiObject = new JSONObject();
            notiObject.put("title", title);
            notiObject.put("body", body);
            notiObject.put("icon", "ic_launcher");

            mainObj.put("notification", notiObject);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, postUrl, mainObj, response -> {
                // success
            }, error -> {
                // error
            }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> header = new HashMap<>();
                    header.put("content-type", "application/json");
                    header.put("authorization", "key=" + fcmServerKey);
                    return header;
                }
            };
            requestQueue.add(request);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
