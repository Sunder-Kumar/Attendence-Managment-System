package com.example.attendencemanagmentsystem.network;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.attendencemanagmentsystem.student.network.StudentApiClient;
import com.example.attendencemanagmentsystem.student.network.StudentApiService;
import com.example.attendencemanagmentsystem.teacher.network.ApiClient;
import com.example.attendencemanagmentsystem.teacher.network.ApiService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClientProvider {

    private static final String TAG = "ApiClientProvider";

    private static volatile ApiService teacherApiService;
    private static volatile StudentApiService studentApiService;

    private static final ExecutorService executor = Executors.newFixedThreadPool(2);
    private static final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    public interface ApiClientCallback<T> {
        void onClientInitialized(T service);
        void onInitializationError(Exception e);
    }

    public static void getTeacherApiClient(Context context, ApiClientCallback<ApiService> callback) {
        if (teacherApiService != null) {
            mainThreadHandler.post(() -> callback.onClientInitialized(teacherApiService));
            return;
        }

        executor.execute(() -> {
            try {
                // This is the potentially long-running operation
                ApiService service = ApiClient.getApiService(context.getApplicationContext());
                synchronized (ApiClientProvider.class) {
                    if (teacherApiService == null) {
                        teacherApiService = service;
                    }
                }
                mainThreadHandler.post(() -> callback.onClientInitialized(teacherApiService));
            } catch (Exception e) {
                Log.e(TAG, "Failed to initialize Teacher API client", e);
                mainThreadHandler.post(() -> callback.onInitializationError(e));
            }
        });
    }

    public static void getStudentApiClient(Context context, ApiClientCallback<StudentApiService> callback) {
        if (studentApiService != null) {
            mainThreadHandler.post(() -> callback.onClientInitialized(studentApiService));
            return;
        }

        executor.execute(() -> {
            try {
                // This is the potentially long-running operation
                StudentApiService service = StudentApiClient.getApiService(context.getApplicationContext());
                synchronized (ApiClientProvider.class) {
                    if (studentApiService == null) {
                        studentApiService = service;
                    }
                }
                mainThreadHandler.post(() -> callback.onClientInitialized(studentApiService));
            } catch (Exception e) {
                Log.e(TAG, "Failed to initialize Student API client", e);
                mainThreadHandler.post(() -> callback.onInitializationError(e));
            }
        });
    }
}
