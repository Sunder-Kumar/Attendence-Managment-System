package com.example.attendencemanagmentsystem;

import android.app.Application;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Set up the global exception handler
        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
    }
}
