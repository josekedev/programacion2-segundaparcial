package com.bancojaponesa.app;

import android.app.Application;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.bancojaponesa.app.workers.SyncLogsWorker;
import java.util.concurrent.TimeUnit;

public class BancoJaponesaApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        setupWorkManager();
    }

    private void setupWorkManager() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest syncRequest = new PeriodicWorkRequest.Builder(
                SyncLogsWorker.class,
                5, TimeUnit.MINUTES,
                1, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "SyncLogsWork",
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
        );
    }
}
