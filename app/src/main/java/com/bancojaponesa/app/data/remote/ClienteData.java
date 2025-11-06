package com.bancojaponesa.app.data.remote;

public class ClienteData {

    private String ci;
    private String nombreCompleto;
    private String direccion;
    private String telefono;

    public ClienteData(String ci, String nombreCompleto, String direccion, String telefono) {
        this.ci = ci;
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    // Getters
    public String getCi() { return ci; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
}
