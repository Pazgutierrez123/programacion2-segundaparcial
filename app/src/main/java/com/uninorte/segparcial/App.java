package com.uninorte.segparcial;

import android.app.Application;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.uninorte.segparcial.work.LogSyncWorker;

import java.util.concurrent.TimeUnit;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Tarea cada 5 minutos
        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(LogSyncWorker.class, 15, TimeUnit.MINUTES)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "syncLogs",
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }
}
