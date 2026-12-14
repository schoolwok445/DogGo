package com.example.doggo;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class GeminiDAO {

    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent";

    private static final String PROMPT_PREFIX =
            "אתה עוזר של אפליקציית DogGo לטיולי כלבים וגינות בכפר סבא. ענה בעברית קצרה וברורה: ";

    private final RequestQueue queue;

    public GeminiDAO(Context context) {
        queue = Volley.newRequestQueue(context.getApplicationContext());
    }

    public void ask(String question, DataCallback<String> callback) {
        String apiKey = BuildConfig.GEMINI_API_KEY;
        if (apiKey == null || apiKey.trim().isEmpty()) {
            callback.onError(new Exception("יש להזין GEMINI_API_KEY בקובץ local.properties"));
            return;
        }

        String requestBody;
        try {
            JSONObject part = new JSONObject();
            part.put("text", PROMPT_PREFIX + question);
            JSONArray parts = new JSONArray();
            parts.put(part);
            JSONObject content = new JSONObject();
            content.put("parts", parts);
            JSONArray contents = new JSONArray();
            contents.put(content);
            JSONObject body = new JSONObject();
            body.put("contents", contents);
            requestBody = body.toString();
        } catch (Exception e) {
            callback.onError(e);
            return;
        }

        StringRequest request = new StringRequest(
                com.android.volley.Request.Method.POST,
                ENDPOINT,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            callback.onSuccess(parseAnswer(response));
                        } catch (Exception e) {
                            callback.onError(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        int code = error.networkResponse != null ? error.networkResponse.statusCode : 0;
                        if (code > 0) {
                            callback.onError(new Exception("שגיאת Gemini API (" + code + ")"));
                        } else {
                            callback.onError(new Exception("שגיאת תקשורת מול Gemini"));
                        }
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("x-goog-api-key", apiKey.trim());
                return headers;
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }

            @Override
            public byte[] getBody() {
                return requestBody.getBytes(StandardCharsets.UTF_8);
            }

            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                String utf8 = new String(response.data, StandardCharsets.UTF_8);
                return Response.success(utf8, HttpHeaderParser.parseCacheHeaders(response));
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(25000, 0, 1.0f));
        queue.add(request);
    }

    public static String parseAnswer(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            throw new Exception("לא התקבלה תשובה מ-Gemini");
        }
        JSONObject content = candidates.getJSONObject(0).optJSONObject("content");
        if (content == null) {
            throw new Exception("תשובת Gemini ריקה");
        }
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            throw new Exception("תשובת Gemini ריקה");
        }
        String text = parts.getJSONObject(0).optString("text", "").trim();
        if (text.isEmpty()) {
            throw new Exception("תשובת Gemini ריקה");
        }
        return text;
    }
}
