package com.manucci;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    public boolean registrarIngreso(Vehiculo vehiculo) {
        String sql = "INSERT INTO vehiculos (placa, hora_entrada, estado) VALUES (?, ?, ?)";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, vehiculo.getPlaca());
            ps.setTimestamp(2, Timestamp.valueOf(vehiculo.getHoraEntrada()));
            ps.setString(3, vehiculo.getEstado());
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.out.println("Error al registrar ingreso: " + e.getMessage());
            return false;
        }
    }

    public List<Vehiculo> obtenerActivos() {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id, placa, hora_entrada, estado FROM vehiculos WHERE estado = 'Activo'";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                lista.add(new Vehiculo(
                    rs.getInt("id"),
                    rs.getString("placa"),
                    rs.getTimestamp("hora_entrada").toLocalDateTime(),
                    rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener vehículos activos: " + e.getMessage());
        }
        return lista;
    }

    public int obtenerCantidadOcupados() {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE estado = 'Activo'";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error al contar ocupados: " + e.getMessage());
        }
        return 0;
    }

   public Vehiculo registrarSalida(String placa, double precioPorHora) {
        String sqlSelect = "SELECT id, hora_entrada FROM vehiculos WHERE placa = ? AND estado = 'Activo'";
        String sqlUpdate = "UPDATE vehiculos SET hora_salida = ?, monto_pagar = ?, estado = 'Retirado' WHERE id = ?";
        
        try (Connection con = Conexion.conectar()) {
            if (con == null) return null;
            
            try (PreparedStatement psSelect = con.prepareStatement(sqlSelect)) {
                psSelect.setString(1, placa);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        int id = rs.getInt("id");
                        LocalDateTime entrada = rs.getTimestamp("hora_entrada").toLocalDateTime();
                        LocalDateTime salida = LocalDateTime.now();
                        
                        // --- APLICAMOS EL ALGORITMO DE HORA Y FRACCIÓN ---
                        GestorTarifa gestor = new GestorTarifa(precioPorHora);
                        double montoCalculado = gestor.calcularCobro(entrada, salida);
                        
                        Vehiculo v = new Vehiculo(id, placa, entrada, "Retirado");
                        v.setHoraSalida(salida);
                        v.setMontoPagar(montoCalculado);
                        
                        try (PreparedStatement psUpdate = con.prepareStatement(sqlUpdate)) {
                            psUpdate.setTimestamp(1, Timestamp.valueOf(salida));
                            psUpdate.setDouble(2, v.getMontoPagar());
                            psUpdate.setInt(3, id);
                            psUpdate.executeUpdate();
                        }
                        return v;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al registrar salida: " + e.getMessage());
        }
        return null;
    }
}