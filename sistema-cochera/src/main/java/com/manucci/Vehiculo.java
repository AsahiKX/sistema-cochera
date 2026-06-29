package com.manucci;

import java.time.LocalDateTime;

public class Vehiculo {
    private int id;
    private String placa;
    private LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private double montoPagar;
    private String estado; // "Activo" o "Retirado"

    // Constructor para nuevos ingresos
    public Vehiculo(String placa) {
        this.placa = placa;
        this.horaEntrada = LocalDateTime.now();
        this.estado = "Activo";
    }

    // Constructor completo para leer de la base de datos
    public Vehiculo(int id, String placa, LocalDateTime horaEntrada, String estado) {
        this.id = id;
        this.placa = placa;
        this.horaEntrada = horaEntrada;
        this.estado = estado;
    }

    // Getters y Setters
    public int getId() { return id; }
    public String getPlaca() { return placa; }
    public LocalDateTime getHoraEntrada() { return horaEntrada; }
    public LocalDateTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalDateTime horaSalida) { this.horaSalida = horaSalida; }
    public double getMontoPagar() { return montoPagar; }
    public void setMontoPagar(double montoPagar) { this.montoPagar = montoPagar; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}