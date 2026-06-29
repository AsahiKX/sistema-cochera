package com.manucci;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;

    public VentanaLogin() {
        // 1. Configuración básica de la ventana
        setTitle("Acceso al Sistema");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setLayout(null); // Usamos posicionamiento absoluto por ahora para simplicidad

        // 2. Crear componentes
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setBounds(30, 30, 80, 25);
        add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setBounds(110, 30, 140, 25);
        add(txtUsuario);

        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setBounds(30, 70, 80, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(110, 70, 140, 25);
        add(txtPassword);

        btnIngresar = new JButton("Ingresar");
        btnIngresar.setBounds(100, 110, 100, 30);
        add(btnIngresar);

       // 3. Lógica del botón (Conectado a MySQL)
        btnIngresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String user = txtUsuario.getText().trim();
                String pass = new String(txtPassword.getPassword());

                if (user.isEmpty() || pass.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Por favor, llene todos los campos.");
                    return;
                }

                UsuarioDAO dao = new UsuarioDAO();
                Usuario usuarioLogueado = dao.validarLogin(user, pass);

                if (usuarioLogueado != null) {
                    // Si entra un trabajador, marcamos su tarjeta de asistencia
                    dao.registrarHoraEntrada(usuarioLogueado.getId());
                    
                    // Abrimos la cochera y le pasamos el objeto Usuario entero
                    VentanaPrincipal principal = new VentanaPrincipal(usuarioLogueado);
                    principal.setVisible(true);
                    dispose(); 
                } else {
                    JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos.");
                }
            }
        });
    }
}