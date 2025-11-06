package com.bancojaponesa.app.workers;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.bancojaponesa.app.data.local.LogApp;
import com.bancojaponesa.app.data.remote.ApiResponse;
import com.bancojaponesa.app.data.remote.ApiService;
import com.bancojaponesa.app.data.remote.RetrofitClient;
import com.bancojaponesa.app.data.repository.LogRepository;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SyncLogsWorker extends Worker {

    private final LogRepository logRepository;

    public SyncLogsWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        logRepository = new LogRepository(context);
    }

    @NonNull
    @Override
    public Result doWork() {
        final CountDownLatch latch = new CountDownLatch(1);
        final Result[] result = {Result.success()};

        logRepository.getAllLogs(logs -> {
            if (logs == null || logs.isEmpty()) {
                latch.countDown();
                return;
            }

            ApiService apiService = RetrofitClient.getApiService();
            Call<ApiResponse> call = apiService.sincronizarLogs(logs);

            call.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (response.isSuccessful()) {
                        logRepository.deleteAllLogs(() -> {
                            logRepository.insertLog(
                                    "Sincronizados " + logs.size() + " logs exitosamente",
                                    "SyncLogsWorker"
                            );
                        });
                        result[0] = Result.success();
                    } else {
                        logRepository.insertLog(
                                "Error al sincronizar logs: " + response.code(),
                                "SyncLogsWorker"
                        );
                        result[0] = Result.retry();
                    }
                    latch.countDown();
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    logRepository.insertLog(
                            "Excepción en sincronización: " + t.getMessage(),
                            "SyncLogsWorker"
                    );
                    result[0] = Result.retry();
                    latch.countDown();
                }
            });
        });

        try {
            latch.await();
        } catch (InterruptedException e) {
            return Result.failure();
        }

        return result[0];
    }
}
