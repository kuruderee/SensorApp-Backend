package com.example.androidProjee.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;
import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@Service
public class TuyaService {

    @Value("${tuya.uid}")
    private String TUYA_UID ;
    @Value("${tuya.client.id}")
    private String CLIENT_ID ;
    @Value("${tuya.client.secret}")
    private String CLIENT_SECRET ;
    @Value("${tuya.callback.url}")
    private String callback;
    @Value("${tuya.base.url}")
    private String BASE_URL;

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();
    private String accessToken = null;

    public String getStreamUrl(String deviceId) {
        int retryCount = 0;
        int maxRetries = 5;

        System.out.println("TUYA: Servis Başlatıldı. Hedef Cihaz: " + deviceId);

        while (retryCount < maxRetries) {
            try {
                if (accessToken == null) refreshAccessToken();

                String path = "/v1.0/devices/" + deviceId + "/stream/actions/allocate";
                String bodyJson = "{\"type\":\"hls\"}";

                Request request = buildSignedRequest(path, "POST", bodyJson);

                System.out.println("TUYA: İstek gönderiliyor... (Deneme: " + (retryCount + 1) + ")");

                try (Response response = client.newCall(request).execute()) {
                    String resStr = response.body().string();
                    System.out.println("TUYA CEVAP: " + resStr);

                    if (response.isSuccessful()) {
                        JsonObject json = gson.fromJson(resStr, JsonObject.class);

                        if (json.get("success").getAsBoolean() && json.has("result")) {
                            JsonObject result = json.getAsJsonObject("result");
                            if (result.has("url")) {
                                String url = result.get("url").getAsString();
                                System.out.println("TUYA: Link başarıyla alındı!");
                                return url;
                            }
                        } else {
                            if (json.get("code").getAsInt() == 1004 || json.get("code").getAsInt() == 1010) {
                                System.out.println("TUYA: Token geçersiz, yenileniyor...");
                                accessToken = null;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            retryCount++;
            try { Thread.sleep(3500); } catch (InterruptedException e) {}
        }

        System.out.println("TUYA: Kamera uyanamadı veya cevap vermedi.");
        return null;
    }


    public String getPlaybackUrl(String deviceId, long startTime, long endTime) {

        if (String.valueOf(startTime).length() > 10) {
            startTime = startTime / 1000;
        }
        if (String.valueOf(endTime).length() > 10) {
            endTime = endTime / 1000;
        }

        getStreamUrl(deviceId);

        int retryCount = 0;
        int maxRetries = 3;

        while (retryCount < maxRetries) {
            try {
                if (accessToken == null) refreshAccessToken();


                String path = "/v1.0/devices/" + deviceId + "/stream/actions/allocate";


                JsonObject jsonBody = new JsonObject();
                jsonBody.addProperty("type", "hls");
                jsonBody.addProperty("mode", "replay");
                jsonBody.addProperty("start_time", startTime);
                jsonBody.addProperty("end_time", endTime);

                jsonBody.addProperty("callback", this.callback);

                String bodyString = gson.toJson(jsonBody);

                Request request = buildSignedRequest(path, "POST", bodyString);

                System.out.println("TUYA PLAYBACK İSTEK GÖVDESİ: " + bodyString);

                try (Response response = client.newCall(request).execute()) {
                    String resStr = response.body().string();

                    if (response.isSuccessful()) {
                        JsonObject json = gson.fromJson(resStr, JsonObject.class);

                        if (json.get("success").getAsBoolean() && json.has("result")) {
                            JsonObject result = json.getAsJsonObject("result");
                            if (result.has("url")) {
                                String url = result.get("url").getAsString();
                                System.out.println("PLAYBACK LİNKİ ALINDI: " + url);
                                return url;
                            }
                        } else {
                            System.out.println("TUYA HATA: " + resStr);

                            int code = json.has("code") ? json.get("code").getAsInt() : 0;
                            if (code == 1004 || code == 1010) accessToken = null;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            retryCount++;
            if (retryCount < maxRetries) {
                System.out.println("TUYA: Kamera cevap vermedi, bekleniyor... (" + retryCount + "/" + maxRetries + ")");
                try { Thread.sleep(3000); } catch (InterruptedException e) {}
            }
        }

        System.out.println("TUYA: Playback başarısız.");
        return null;
    }

    public void refreshAccessToken() throws Exception {
        String path = "/v1.0/token?grant_type=1";
        Request request = buildSignedRequest(path, "GET", "");

        try (Response response = client.newCall(request).execute()) {
            String resStr = response.body().string();
            JsonObject json = gson.fromJson(resStr, JsonObject.class);
            if (json.get("success").getAsBoolean()) {
                accessToken = json.getAsJsonObject("result").get("access_token").getAsString();
                System.out.println("TUYA: Yeni Token Alındı: " + accessToken);
            } else {
                System.out.println("TUYA: Token alınamadı! " + resStr);
            }
        }
    }

    private Request buildSignedRequest(String path, String method, String body) throws Exception {
        String t = String.valueOf(System.currentTimeMillis());
        String nonce = UUID.randomUUID().toString();

        String contentHash = sha256(body);

        String stringToSign = method + "\n" + contentHash + "\n" + "" + "\n" + path;

        String signStr = CLIENT_ID + (accessToken == null ? "" : accessToken) + t + nonce + stringToSign;

        String sign = hmacSha256(signStr, CLIENT_SECRET).toUpperCase();

        Request.Builder builder = new Request.Builder()
                .url(BASE_URL + path)
                .addHeader("client_id", CLIENT_ID)
                .addHeader("sign", sign)
                .addHeader("t", t)
                .addHeader("sign_method", "HMAC-SHA256")
                .addHeader("nonce", nonce);

        if (accessToken != null) builder.addHeader("access_token", accessToken);

        if (method.equals("POST")) {
            builder.post(RequestBody.create(body, MediaType.get("application/json; charset=utf-8")));
        } else {
            builder.get();
        }

        return builder.build();
    }


    private String hmacSha256(String data, String key) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        return Hex.encodeHexString(sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    private String sha256(String data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
        return Hex.encodeHexString(hash).toLowerCase();
    }

    public boolean startCameraMove(String deviceId, String directionCode) {
        try {
            if (accessToken == null) refreshAccessToken();
            String path = "/v1.0/devices/" + deviceId + "/commands";

            JsonObject commandObj = new JsonObject();
            commandObj.addProperty("code", "ptz_control");
            commandObj.addProperty("value", directionCode); // "0", "2", "4", "6"

            System.out.println("TUYA: Hareket Başlıyor... Yön: " + directionCode);
            return sendTuyaCommand(path, commandObj);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean stopCameraMove(String deviceId) {
        try {
            if (accessToken == null) refreshAccessToken();
            String path = "/v1.0/devices/" + deviceId + "/commands";

            JsonObject commandObj = new JsonObject();
            commandObj.addProperty("code", "ptz_stop");
            commandObj.addProperty("value", true);

            System.out.println("TUYA: Durdurma komutu gönderildi.");
            return sendTuyaCommand(path, commandObj);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean sendTuyaCommand(String path, JsonObject commandObj) throws Exception {
        com.google.gson.JsonArray commandsArray = new com.google.gson.JsonArray();
        commandsArray.add(commandObj);

        JsonObject bodyJson = new JsonObject();
        bodyJson.add("commands", commandsArray);

        String bodyString = gson.toJson(bodyJson);
        Request request = buildSignedRequest(path, "POST", bodyString);

        try (Response response = client.newCall(request).execute()) {
            return response.isSuccessful(); 
        }
    }
}