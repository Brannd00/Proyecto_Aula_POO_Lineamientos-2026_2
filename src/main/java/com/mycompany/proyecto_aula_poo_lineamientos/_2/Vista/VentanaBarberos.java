/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_aula_poo_lineamientos._2.Vista;


import com.mycompany.proyecto_aula_poo_lineamientos._2.Controlador.BarberiaControlador;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.Barbero;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.EstadoBarbero;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author brann
 */
public class VentanaBarberos extends JPanel {
    private static final Color MORADO = new Color(0x5B3FA6);

    private final BarberiaControlador controlador;

    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(20);
    private final JTextField txtEspecialidad = new JTextField(20);
    private final JTextField txtBuscar = new JTextField(15);

    private final JComboBox<EstadoBarbero> comboEstado =
            new JComboBox<>(EstadoBarbero.values());

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Telefono", "Especialidad", "Estado"}, 0) {

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tablaBarberos = new JTable(modeloTabla);

    public VentanaBarberos(BarberiaControlador controlador) {

        super(new BorderLayout(10, 10));

        this.controlador = controlador;

        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(crearFormulario(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        cargarBarberos();
        conectarEventos();
    }


    private JPanel crearFormulario() {

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));

        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(MORADO),
                "Registrar nuevo barbero"));

        panel.add(new JLabel("Nombre completo:"));
        panel.add(txtNombre);

        panel.add(new JLabel("Telfono:"));
        panel.add(txtTelefono);

        panel.add(new JLabel("Especialidad:"));
        panel.add(txtEspecialidad);

        JButton btnRegistrar = new JButton("Registrar barbero");

        btnRegistrar.setBackground(MORADO);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFocusPainted(false);

        panel.add(new JLabel(""));
        panel.add(btnRegistrar);

        btnRegistrar.addActionListener(e -> registrarBarbero());

        return panel;
    }


    private JScrollPane crearTabla() {

        tablaBarberos.setRowHeight(28);
        tablaBarberos.setFont(new Font("Arial", Font.PLAIN, 13));

        tablaBarberos.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        tablaBarberos.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tablaBarberos);

        scroll.setBorder(BorderFactory.createTitledBorder(
                "Barberos registrados"));

        return scroll;
    }


    private JPanel crearPanelInferior() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrarTodos = new JButton("Mostrar todos");
        JButton btnCambiarEstado = new JButton("Cambiar estado");

        panel.add(new JLabel("Buscar por nombre:"));
        panel.add(txtBuscar);
        panel.add(btnBuscar);
        panel.add(btnMostrarTodos);

        panel.add(new JLabel("Nuevo estado:"));
        panel.add(comboEstado);
        panel.add(btnCambiarEstado);

        btnBuscar.addActionListener(e -> buscarBarbero());

        btnMostrarTodos.addActionListener(e -> cargarBarberos());

        btnCambiarEstado.addActionListener(e -> cambiarEstado());

        return panel;
    }


    private void registrarBarbero() {

        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String especialidad = txtEspecialidad.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty()
                || especialidad.isEmpty()) {

            JOptionPane.showMessageDialog(this,"Completa todos los campos.","Datos incompletos",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        if (!telefono.matches("\\d{7,10}")) {

            JOptionPane.showMessageDialog(this,
                    "El telefono debe tener entre 7 y 10 numeros.",
                    "telefono invaalido",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        try {

            controlador.registrarBarbero(
                    nombre, telefono, especialidad);

            JOptionPane.showMessageDialog(this,
                    "Barbero registrado correctamente.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE);

            limpiarCampos();
            cargarBarberos();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error al registrar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }


    public void cargarBarberos() {

        modeloTabla.setRowCount(0);

        List<Barbero> barberos = controlador.listarBarberos();

        for (Barbero b : barberos) {

            modeloTabla.addRow(new Object[]{
                b.getId(),
                b.getNombre(),
                b.getTelefono(),
                b.getEspecialidad(),
                b.getEstado()
            });
        }
    }


    private void buscarBarbero() {

        String nombre = txtBuscar.getText().trim();

        if (nombre.isEmpty()) {
            cargarBarberos();
            return;
        }

        modeloTabla.setRowCount(0);

        List<Barbero> resultados =
                controlador.buscarBarberosPorNombre(nombre);

        for (Barbero b : resultados) {

            modeloTabla.addRow(new Object[]{
                b.getId(),
                b.getNombre(),
                b.getTelefono(),
                b.getEspecialidad(),
                b.getEstado()
            });
        }

        if (resultados.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "No se encontraron barberos con ese nombre.",
                    "Búsqueda",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }


    private void cambiarEstado() {

        int fila = tablaBarberos.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(this,
                    "Selecciona un barbero de la tabla.",
                    "Selección requerida",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        int id = (int) modeloTabla.getValueAt(fila, 0);

        EstadoBarbero nuevoEstado =
                (EstadoBarbero) comboEstado.getSelectedItem();

        if (nuevoEstado == null) {
            return;
        }

        try {

            controlador.cambiarEstadoBarbero(id, nuevoEstado);

            JOptionPane.showMessageDialog(this,
                    "Estado del barbero actualizado correctamente.",
                    "Actalización exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

            cargarBarberos();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.WARNING_MESSAGE);
        }
    }


    private void limpiarCampos() {

        txtNombre.setText("");
        txtTelefono.setText("");
        txtEspecialidad.setText("");

        txtNombre.requestFocusInWindow();
    }


    private void conectarEventos() {

        txtBuscar.addActionListener((ActionEvent e) -> buscarBarbero());
    }


    public void refrescar() {

        cargarBarberos();
    }
}
