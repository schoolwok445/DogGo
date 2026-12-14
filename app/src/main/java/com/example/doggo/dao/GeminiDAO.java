package com.example.doggo.dao;

import android.os.Handler;
import android.os.Looper;

import com.example.doggo.BuildConfig;
import com.example.doggo.callbacks.DataCallback;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GeminiDAO {

    private static final String GEMINI_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    private static final String SYSTEM_PREFIX =
            "אתה עוזר חכם של אפליקציית DogGo לטיולי כלבים ודוגווקרים בכפר סבא. ענה בעברית ברורה, קצרה ושימושית: ";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void generateResponse(String userPrompt, DataCallback<String> callback) {
        String apiKey = BuildConfig.GEMINI_API_KEY;
        if (apiKey == null || apiKey.trim().isEmpty()) {
            callback.onError(new Exception("יש להוסיף מפתח GEMINI_API_KEY בקובץ local.properties"));
            return;
        }

        executor.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection connection = null;
                try {
                    URL url = new URL(GEMINI_ENDPOINT);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("POST");
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(25000);
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    connection.setRequestProperty("x-goog-api-key", apiKey.trim());

                    JSONObject part = new JSONObject();
                    part.put("text", SYSTEM_PREFIX + userPrompt);
                    JSONArray parts = new JSONArray();
                    parts.put(part);
                    JSONObject content = new JSONObject();
                    content.put("parts", parts);
                    JSONArray contents = new JSONArray();
                    contents.put(content);
                    JSONObject body = new JSONObject();
                    body.put("contents", contents);

                    byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
                    OutputStream os = connection.getOutputStream();
                    os.write(payload);
                    os.flush();
                    os.close();

                    int code = connection.getResponseCode();
                    InputStream stream = (code >= 200 && code < 300)
                            ? connection.getInputStream()
                            : connection.getErrorStream();
                    String responseBody = readStream(stream);

                    if (code < 200 || code >= 300) {
                        throw new Exception("שגיאת Gemini API (" + code + ")");
                    }

                    String answerText = parseGeminiText(responseBody);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSuccess(answerText);
                        }
                    });
                } catch (Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(e);
                        }
                    });
                } finally {
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
            }
        });
    }

    public static String parseGeminiText(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            throw new Exception("לא התקבלה תשובה מ-Gemini");
        }
        JSONObject firstCandidate = candidates.getJSONObject(0);
        JSONObject content = firstCandidate.optJSONObject("content");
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

    private String readStream(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }
}
