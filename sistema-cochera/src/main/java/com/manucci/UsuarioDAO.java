package com.manucci;

import java.sql.*;
import java.time.LocalDateTime;

public class UsuarioDAO {

    public Usuario validarLogin(String username, String password) {
        String sql = "SELECT id, username, rol FROM usuarios WHERE username = ? AND password = ?";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("rol")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al validar login: " + e.getMessage());
        }
        return null;
    }

    public void registrarHoraEntrada(int idUsuario) {
        String sql = "INSERT INTO asistencia (id_usuario, hora_entrada) VALUES (?, ?)";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idUsuario);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            System.out.println("Asistencia registrada en BD.");
            
        } catch (SQLException e) {
            System.out.println("Error al registrar asistencia: " + e.getMessage());
        }
    }
}