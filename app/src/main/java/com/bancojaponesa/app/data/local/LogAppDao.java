package com.bancojaponesa.app.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface LogAppDao {

    @Insert
    void insert(LogApp log);

    @Query("SELECT * FROM logs_app ORDER BY fechaHora DESC")
    List<LogApp> getAllLogs();

    @Query("DELETE FROM logs_app")
    void deleteAll();

    @Delete
    void delete(LogApp... logs);
}
