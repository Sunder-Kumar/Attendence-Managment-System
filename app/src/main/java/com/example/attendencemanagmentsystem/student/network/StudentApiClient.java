package com.example.attendencemanagmentsystem.student.network;

import android.content.Context;

import com.example.attendencemanagmentsystem.BuildConfig;
import com.example.attendencemanagmentsystem.student.utils.StudentSessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class StudentApiClient {

    private static Retrofit retrofit = null;
    private static StudentApiService apiService = null;

    public static StudentApiService getApiService(Context context) {
        if (apiService == null) {
            apiService = getClient(context).create(StudentApiService.class);
        }
        return apiService;
    }

    public static Retrofit getClient(Context context) {
        // Re-initializing retrofit client for the student module to ensure independence
        // In a real-world app, this would be a shared singleton.
        
        final StudentSessionManager sessionManager = new StudentSessionManager(context.getApplicationContext());

        Interceptor authInterceptor = new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request.Builder requestBuilder = chain.request().newBuilder();
                String token = sessionManager.fetchAuthToken();
                if (token != null && !token.isEmpty()) {
                    requestBuilder.addHeader("Authorization", "Bearer " + token);
                }
                return chain.proceed(requestBuilder.build());
            }
        };

        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit;
    }
}
