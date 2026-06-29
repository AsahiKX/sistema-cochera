package com.manucci;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private JTextField txtPlaca;
    private JButton btnIngreso;
    private JButton btnSalida;
    private JTable tablaVehiculos;
    private DefaultTableModel modeloTabla;
    private JLabel lblReloj;
    private GeneradorPDF generadorPDF = new GeneradorPDF();
    private JButton btnAdmin;
    // Conectores lógicos de la cochera
    private VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final int CAPACIDAD_MAXIMA = 10;
    private DateTimeFormatter formatoFechaHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public VentanaPrincipal(Usuario usuarioLogueado) {
        // 1. Configuración de la Ventana
        setTitle("Cochera Manucci - Operador: " + usuarioLogueado.getUsername());
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 240, 240));

        // 2. Título Superior
        JLabel titulo = new JLabel("Panel de Control - Estacionamiento");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBounds(20, 20, 350, 30);
        add(titulo);

        // 3. Reloj en vivo
        lblReloj = new JLabel();
        lblReloj.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 14));
        lblReloj.setForeground(new Color(50, 50, 50));
        lblReloj.setBounds(440, 25, 250, 20);
        add(lblReloj);
        iniciarReloj();

        // 4. Panel de Controles
        JPanel panelControles = new JPanel();
        panelControles.setLayout(null);
        panelControles.setBounds(20, 70, 640, 80);
        panelControles.setBorder(BorderFactory.createTitledBorder("Gestión de Autos (Exclusivo)"));
        add(panelControles);

        JLabel lblPlaca = new JLabel("Placa del Auto:");
        lblPlaca.setBounds(20, 30, 100, 25);
        panelControles.add(lblPlaca);

        txtPlaca = new JTextField();
        txtPlaca.setBounds(120, 30, 150, 25);
        txtPlaca.setFont(new Font("Arial", Font.BOLD, 14));
        panelControles.add(txtPlaca);

        btnIngreso = new JButton("Registrar Ingreso");
        btnIngreso.setBounds(290, 30, 150, 25);
        panelControles.add(btnIngreso);

        btnSalida = new JButton("Registrar Salida");
        btnSalida.setBounds(450, 30, 150, 25);
        panelControles.add(btnSalida);

        // Botón exclusivo de administración (fuera del panel de registro)
        btnAdmin = new JButton("⚙️ Panel de Administración");
        btnAdmin.setBounds(450, 410, 210, 30);
        btnAdmin.setBackground(new Color(50, 50, 50));
        btnAdmin.setForeground(Color.WHITE);
        add(btnAdmin);
        
        // Acción de prueba para el botón
        btnAdmin.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Acceso concedido a configuraciones maestras.");
        });

        // 5. Tabla de Vehículos Activos
        String[] columnas = {"ID", "Placa", "Hora Entrada", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaVehiculos = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaVehiculos);
        scrollTabla.setBounds(20, 170, 640, 260);
        add(scrollTabla);

        // 6. Cargar datos iniciales en la tabla
        actualizarTabla();

        // 7. Eventos de los Botones
        btnIngreso.addActionListener(e -> proscesarIngreso());
        btnSalida.addActionListener(e -> procesarSalida());

        // --- 8. FILTRO DE SEGURIDAD POR ROLES ---
        if (usuarioLogueado.getRol().equalsIgnoreCase("Trabajador")) {
            // Si es un trabajador normal, le ocultamos las funciones gerenciales
            btnAdmin.setVisible(false);
        }
    }

    private void iniciarReloj() {
        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
            lblReloj.setText("F. Hora: " + LocalDateTime.now().format(formatoFechaHora));
        });
        timer.start();
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0); // Limpiar filas anteriores
        List<Vehiculo> activos = vehiculoDAO.obtenerActivos();
        for (Vehiculo v : activos) {
            Object[] fila = {
                v.getId(),
                v.getPlaca(),
                v.getHoraEntrada().format(formatoFechaHora),
                v.getEstado()
            };
            modeloTabla.addRow(fila);
        }
    }

    private void proscesarIngreso() {
        String placa = txtPlaca.getText().trim().toUpperCase();
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese una placa válida.");
            return;
        }

        if (vehiculoDAO.obtenerCantidadOcupados() >= CAPACIDAD_MAXIMA) {
            JOptionPane.showMessageDialog(this, "Cochera llena. Capacidad máxima alcanzada.");
            return;
        }

        Vehiculo nuevo = new Vehiculo(placa);
        if (vehiculoDAO.registrarIngreso(nuevo)) {
            JOptionPane.showMessageDialog(this, "¡Auto " + placa + " registrado con éxito!");
            txtPlaca.setText("");
            actualizarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar el ingreso en la base de datos.");
        }
    }

    private void procesarSalida() {
        String placa = txtPlaca.getText().trim().toUpperCase();
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la placa del auto que se retira.");
            return;
        }

        Vehiculo retirado = vehiculoDAO.registrarSalida(placa, 5.00);
       if (retirado != null) {
            // 1. Generamos el ticket en PDF
            generadorPDF.crearTicket(retirado);
            
            // 2. Mostramos el mensaje en pantalla
            JOptionPane.showMessageDialog(this, "Salida procesada.\nPlaca: " + placa + "\nMonto base cobrado: S/. " + retirado.getMontoPagar() + "\n¡Ticket PDF generado!");
            
            // 3. Limpiamos la caja y actualizamos la tabla
            txtPlaca.setText("");
            actualizarTabla();
        }
            
        else {
            JOptionPane.showMessageDialog(this, "No se encontró ningún auto activo con la placa: " + placa);
        }
    }
}