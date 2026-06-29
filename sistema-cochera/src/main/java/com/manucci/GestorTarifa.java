package com.manucci;

import java.time.Duration;
import java.time.LocalDateTime;

public class GestorTarifa {
    
    private double precioPorHora;

    public GestorTarifa(double precioPorHora) {
        this.precioPorHora = precioPorHora;
    }

    public double calcularCobro(LocalDateTime entrada, LocalDateTime salida) {
        // 1. Calculamos la diferencia exacta en minutos
        long minutosTotales = Duration.between(entrada, salida).toMinutes();
        
        // Si sale en el mismo minuto que entró, le cobramos mínimo 1 hora por ocupar el espacio
        if (minutosTotales == 0) {
            minutosTotales = 1;
        }

        // 2. Regla de "Hora o Fracción": 
        // Dividimos los minutos entre 60 y Math.ceil obliga a redondear siempre hacia arriba.
        // Ejemplo: 61 minutos = 1.01 horas -> Math.ceil lo convierte en 2.0 horas a cobrar.
        double horasACobrar = Math.ceil(minutosTotales / 60.0);

        // 3. Devolvemos el total
        return horasACobrar * precioPorHora;
    }
}