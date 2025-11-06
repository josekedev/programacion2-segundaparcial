package com.bancojaponesa.app.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "logs_app")
public class LogApp {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long fechaHora;
    private String descripcionError;
    private String claseOrigen;

    public LogApp(long fechaHora, String descripcionError, String claseOrigen) {
        this.fechaHora = fechaHora;
        this.descripcionError = descripcionError;
        this.claseOrigen = claseOrigen;
    }

    // Getters y Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(long fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getDescripcionError() {
        return descripcionError;
    }

    public void setDescripcionError(String descripcionError) {
        this.descripcionError = descripcionError;
    }

    public String getClaseOrigen() {
        return claseOrigen;
    }

    public void setClaseOrigen(String claseOrigen) {
        this.claseOrigen = claseOrigen;
    }
}
