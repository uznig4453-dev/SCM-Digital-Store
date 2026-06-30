package com.example.still.services;

import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AuthService {

    private static final String TAG = "AuthService";
    private static final String SUPABASE_URL = "https://eoszgjeraobbieohdqlb.supabase.co"; // Ваш URL
    private static final String SUPABASE_ANON_KEY = "sb_publishable_wQTH3FAetLkfXuuaQ52XJg_JLo4L4qn";

    private static OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    private static Gson gson = new Gson();

    /**
     * Регистрация нового пользователя
     */
    public static Result register(String email, String password) {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("email", email);
            json.addProperty("password", password);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json"),
                    json.toString()
            );

            Request request = new Request.Builder()
                    .url(SUPABASE_URL + "/auth/v1/signup")
                    .addHeader("apikey", SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            Response response = client.newCall(request).execute();
            String responseBody = response.body().string();

            if (response.isSuccessful()) {
                Log.d(TAG, "Регистрация успешна: " + email);
                return Result.success("Регистрация успешна! Проверьте email для подтверждения.");
            } else {
                Log.e(TAG, "Ошибка регистрации: " + responseBody);
                // Парсим ошибку из ответа
                try {
                    JsonObject errorJson = JsonParser.parseString(responseBody).getAsJsonObject();
                    String errorMsg = errorJson.get("msg").getAsString();
                    return Result.error(errorMsg);
                } catch (Exception e) {
                    return Result.error("Ошибка регистрации: " + responseBody);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Ошибка: " + e.getMessage());
            return Result.error("Ошибка сети: " + e.getMessage());
        }
    }

    /**
     * Вход пользователя
     */
    public static Result login(String email, String password) {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("email", email);
            json.addProperty("password", password);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json"),
                    json.toString()
            );

            Request request = new Request.Builder()
                    .url(SUPABASE_URL + "/auth/v1/token?grant_type=password")
                    .addHeader("apikey", SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            Response response = client.newCall(request).execute();
            String responseBody = response.body().string();

            if (response.isSuccessful()) {
                Log.d(TAG, "Вход успешен: " + email);
                // Сохраняем токен для дальнейшего использования
                try {
                    JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                    String accessToken = jsonResponse.get("access_token").getAsString();
                    // Здесь можно сохранить токен в SharedPreferences
                    return Result.success(accessToken);
                } catch (Exception e) {
                    return Result.success("Вход выполнен успешно!");
                }
            } else {
                Log.e(TAG, "Ошибка входа: " + responseBody);
                try {
                    JsonObject errorJson = JsonParser.parseString(responseBody).getAsJsonObject();
                    String errorMsg = errorJson.get("msg").getAsString();
                    return Result.error(errorMsg);
                } catch (Exception e) {
                    return Result.error("Неверный email или пароль");
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Ошибка: " + e.getMessage());
            return Result.error("Ошибка сети: " + e.getMessage());
        }
    }

    /**
     * Выход пользователя
     */
    public static Result logout(String accessToken) {
        try {
            Request request = new Request.Builder()
                    .url(SUPABASE_URL + "/auth/v1/logout")
                    .addHeader("apikey", SUPABASE_ANON_KEY)
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .post(RequestBody.create(MediaType.parse("application/json"), "{}"))
                    .build();

            Response response = client.newCall(request).execute();

            if (response.isSuccessful()) {
                Log.d(TAG, "Выход успешен");
                return Result.success("Выход выполнен");
            } else {
                return Result.error("Ошибка выхода");
            }
        } catch (IOException e) {
            return Result.error("Ошибка сети: " + e.getMessage());
        }
    }

    /**
     * Проверка email (подтверждение)
     */
    public static Result resendConfirmation(String email) {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("email", email);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json"),
                    json.toString()
            );

            Request request = new Request.Builder()
                    .url(SUPABASE_URL + "/auth/v1/recover")
                    .addHeader("apikey", SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            Response response = client.newCall(request).execute();

            if (response.isSuccessful()) {
                return Result.success("Письмо с подтверждением отправлено");
            } else {
                return Result.error("Ошибка отправки письма");
            }
        } catch (IOException e) {
            return Result.error("Ошибка сети: " + e.getMessage());
        }
    }
    // Выход
    public static Result logout() {
        try {
            // Очищаем локальные данные
            // В реальном приложении здесь нужно очистить токен

            Log.d(TAG, "Выход успешен");
            return Result.success("Выход выполнен");
        } catch (Exception e) {
            return Result.error("Ошибка выхода: " + e.getMessage());
        }
    }

    /**
     * Класс для результата операций
     */
    public static class Result {
        private final String data;
        private final String error;
        private final boolean success;

        private Result(String data, String error, boolean success) {
            this.data = data;
            this.error = error;
            this.success = success;
        }

        public static Result success(String data) {
            return new Result(data, null, true);
        }

        public static Result error(String error) {
            return new Result(null, error, false);
        }

        public String getData() {
            return data;
        }

        public String getError() {
            return error;
        }


        public boolean isSuccess() {
            return success;
        }
    }
}