package com.pinkverse.ai;

import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.*;

public class GeminiClient {
    public interface Callback { void onSuccess(String text); void onError(String message); }
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final String MODEL = "gemini-2.5-flash";

    public static void reply(String apiKey, String characterName, String characterDescription,
                             List<LocalStore.ChatMessage> history, String newMessage, Callback callback) {
        EXECUTOR.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String url = "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent";
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(60000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setRequestProperty("x-goog-api-key", apiKey);

                JSONArray contents = new JSONArray();
                int start = Math.max(0, history.size() - 16);
                for (int i = start; i < history.size(); i++) {
                    LocalStore.ChatMessage m = history.get(i);
                    JSONObject item = new JSONObject();
                    item.put("role", "model".equals(m.role) ? "model" : "user");
                    JSONArray parts = new JSONArray();
                    parts.put(new JSONObject().put("text", m.body));
                    item.put("parts", parts);
                    contents.put(item);
                }

                String system = "أنت شخصية اسمها " + characterName + ". وصف الشخصية: " +
                        characterDescription + ". تحدث بشكل طبيعي وودود، وافهم الدارجة المغربية والعربية. " +
                        "حافظ على اتساق الشخصية، ولا تدّع أنك إنسان حقيقي.";
                JSONObject userItem = new JSONObject();
                userItem.put("role", "user");
                JSONArray userParts = new JSONArray();
                userParts.put(new JSONObject().put("text", system + "\n\nرسالة المستخدم: " + newMessage));
                userItem.put("parts", userParts);
                contents.put(userItem);

                JSONObject body = new JSONObject();
                body.put("contents", contents);
                JSONObject generation = new JSONObject();
                generation.put("temperature", 0.85);
                generation.put("maxOutputTokens", 700);
                body.put("generationConfig", generation);

                byte[] data = body.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = connection.getOutputStream()) { os.write(data); }

                int status = connection.getResponseCode();
                InputStream stream = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
                String response = readAll(stream);
                if (status < 200 || status >= 300) {
                    callback.onError("Gemini (" + status + "): " + response);
                    return;
                }
                JSONObject json = new JSONObject(response);
                String text = json.getJSONArray("candidates").getJSONObject(0)
                        .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
                callback.onSuccess(text);
            } catch (Exception e) {
                callback.onError(e.getMessage() == null ? "تعذر الاتصال بـ Gemini" : e.getMessage());
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private static String readAll(InputStream in) throws IOException {
        if (in == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096]; int n;
        while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
        return out.toString("UTF-8");
    }
}
