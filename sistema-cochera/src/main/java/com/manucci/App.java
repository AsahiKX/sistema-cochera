package com.manucci;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        // Ejecutamos la interfaz gráfica en el hilo correcto de Swing
        SwingUtilities.invokeLater(() -> {
            VentanaLogin login = new VentanaLogin();
            login.setVisible(true);
        });
    }
}