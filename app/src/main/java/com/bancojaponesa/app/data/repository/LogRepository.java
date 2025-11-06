package com.bancojaponesa.app.data.repository;

import android.content.Context;
import com.bancojaponesa.app.data.local.AppDatabase;
import com.bancojaponesa.app.data.local.LogApp;
import com.bancojaponesa.app.data.local.LogAppDao;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LogRepository {

    private final LogAppDao dao;
    private final ExecutorService executorService;

    public LogRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        dao = db.logAppDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insertLog(String descripcion, String clase) {
        executorService.execute(() -> {
            LogApp log = new LogApp(
                    System.currentTimeMillis(),
                    descripcion,
                    clase
            );
            dao.insert(log);
        });
    }

    public interface LogsCallback {
        void onLogsLoaded(List<LogApp> logs);
    }

    public void getAllLogs(LogsCallback callback) {
        executorService.execute(() -> {
            List<LogApp> logs = dao.getAllLogs();
            callback.onLogsLoaded(logs);
        });
    }

    public void deleteAllLogs(Runnable onComplete) {
        executorService.execute(() -> {
            dao.deleteAll();
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }
}
