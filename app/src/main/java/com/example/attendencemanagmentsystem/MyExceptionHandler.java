package com.example.attendencemanagmentsystem;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Looper;

import java.io.PrintWriter;
import java.io.StringWriter;

public class MyExceptionHandler implements Thread.UncaughtExceptionHandler {

    private final Context myContext;

    public MyExceptionHandler(Context context) {
        myContext = context;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable exception) {
        final StringWriter stackTrace = new StringWriter();
        exception.printStackTrace(new PrintWriter(stackTrace));

        // Create a Looper to show an AlertDialog
        if (Looper.myLooper() == null) {
            Looper.prepare();
        }

        new AlertDialog.Builder(myContext)
                .setTitle("App Crashed")
                .setMessage(stackTrace.toString())
                .setPositiveButton("Copy & Close", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Copy to clipboard
                        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) myContext.getSystemService(Context.CLIPBOARD_SERVICE);
                        android.content.ClipData clip = android.content.ClipData.newPlainText("stack_trace", stackTrace.toString());
                        clipboard.setPrimaryClip(clip);

                        // Close the app
                        System.exit(1);
                    }
                })
                .setNegativeButton("Close", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        System.exit(1);
                    }
                })
                .show();

        Looper.loop();
    }
}
