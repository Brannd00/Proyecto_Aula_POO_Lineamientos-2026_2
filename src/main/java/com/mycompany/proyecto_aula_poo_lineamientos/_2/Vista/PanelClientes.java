/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_aula_poo_lineamientos._2.Vista;


import com.mycompany.proyecto_aula_poo_lineamientos._2.Controlador.BarberiaControlador;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.Cliente;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.Cita;
/**
 *
 * @author juan_
 */

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class PanelClientes extends JPanel {
    
      private final BarberiaControlador controlador;

    private final JTextField txtNombre = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JTextField txtBuscar = new JTextField(15);
    
      private final DefaultTableModel modeloTabla =
            new DefaultTableModel(
                    new String[]{"ID", "Nombre", "Telefono",
                        "Correo", "Fecha de registro"}, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modeloTabla);

    public PanelClientes(BarberiaControlador controlador) {

        this.controlador = controlador;

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        add(crearFormulario(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearBotones(), BorderLayout.SOUTH);

        refrescar();
    }
    
     private JPanel crearFormulario() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.setBorder(
                BorderFactory.createTitledBorder("Datos del cliente"));

        JPanel campos = new JPanel(new GridLayout(3, 2, 8, 8));

        campos.add(new JLabel("Nombre:"));
        campos.add(txtNombre);

        campos.add(new JLabel("TelEfono:"));
        campos.add(txtTelefono);

        campos.add(new JLabel("Correo:"));
        campos.add(txtCorreo);

        JPanel botones = new JPanel(new GridLayout(1, 3, 8, 8));

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnLimpiar = new JButton("Limpiar");

        btnRegistrar.addActionListener(e -> registrarCliente());
        btnActualizar.addActionListener(e -> actualizarCliente());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        botones.add(btnRegistrar);
        botones.add(btnActualizar);
        botones.add(btnLimpiar);

        panel.add(campos, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        return panel;
    }

    
     private JPanel crearTabla() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel buscador = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnTodos = new JButton("Ver todos");

        buscador.add(new JLabel("Buscar por nombre:"));
        buscador.add(txtBuscar);
        buscador.add(btnBuscar);
        buscador.add(btnTodos);

        btnBuscar.addActionListener(e -> buscarCliente());
        btnTodos.addActionListener(e -> refrescar());

        tabla.setRowHeight(28);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                cargarClienteSeleccionado();
            }
        });
        
         panel.add(buscador, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        return panel;
    }
      private JPanel crearBotones() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 8, 8));

        JButton btnEliminar = new JButton("Eliminar cliente");
        JButton btnHistorial = new JButton("Consultar historial");

        btnEliminar.addActionListener(e -> eliminarCliente());
        btnHistorial.addActionListener(e -> consultarHistorial());

        panel.add(btnHistorial);
        panel.add(btnEliminar);

        return panel;
    }
       private void registrarCliente() {

        try {

            controlador.registrarCliente(
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim()
            );

            JOptionPane.showMessageDialog(
                    this, "Cliente registrado correctamente.");

            refrescar();
            limpiarCampos();

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());
        }
    }
       
          private void actualizarCliente() {

        try {

            int id = obtenerIdSeleccionado();

            controlador.actualizarCliente(
                    id,
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim()
            );

            JOptionPane.showMessageDialog(
                    this, "Cliente actualizado correctamente.");

            refrescar();
            limpiarCampos();

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());
        }
    }
 private void eliminarCliente() {

        try {

            int id = obtenerIdSeleccionado();

            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro de eliminar este cliente?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION
            );

            if (respuesta == JOptionPane.YES_OPTION) {

                controlador.eliminarCliente(id);

                JOptionPane.showMessageDialog(
                        this, "Cliente eliminado correctamente.");

                refrescar();
                limpiarCampos();
            }

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarError(e.getMessage());
        }
    }
  private void buscarCliente() {

        String nombre = txtBuscar.getText().trim();

        cargarTabla(
                controlador.buscarClientesPorNombre(nombre)
        );
    }
 private void consultarHistorial() {

        try {

            int id = obtenerIdSeleccionado();

            List<Cita> historial =
                    controlador.consultarHistorialCliente(id);

            if (historial.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "El cliente no tiene citas atendidas.");

                return;
            }

            StringBuilder resultado = new StringBuilder();

            for (Cita cita : historial) {

                resultado.append("Fecha: ")
                        .append(cita.getFecha())
                        .append("\nHora: ")
                        .append(cita.getHora())
                        .append("\nBarbero: ")
                        .append(cita.getBarbero().getNombre())
                        .append("\nEstado: ")
                        .append(cita.getEstado())
                        .append("\nTotal: $")
                        .append(cita.calcularTotal())
                        .append("\n-------------------------\n");
            }

            JTextArea area = new JTextArea(
                    resultado.toString(), 15, 40);

            area.setEditable(false);

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Historial del cliente",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());
        }
    }
 private void cargarTabla(List<Cliente> clientes) {

        modeloTabla.setRowCount(0);

        for (Cliente c : clientes) {

            modeloTabla.addRow(new Object[]{
                c.getId(),
                c.getNombre(),
                c.getTelefono(),
                c.getCorreo(),
                c.getFechaRegistro()
            });
        }
    }
 
   private void cargarClienteSeleccionado() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            return;
        }

        int filaModelo = tabla.convertRowIndexToModel(fila);

        txtNombre.setText(
                String.valueOf(modeloTabla.getValueAt(filaModelo, 1)));

        txtTelefono.setText(
                String.valueOf(modeloTabla.getValueAt(filaModelo, 2)));

        Object correo = modeloTabla.getValueAt(filaModelo, 3);

        txtCorreo.setText(correo == null ? "" : correo.toString());
    }
       private int obtenerIdSeleccionado() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente de la tabla.");
        }

        int filaModelo = tabla.convertRowIndexToModel(fila);

        return (int) modeloTabla.getValueAt(filaModelo, 0);
    }
       
        private void limpiarCampos() {

        tabla.clearSelection();

        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
    }
        
          public void refrescar() {

        cargarTabla(controlador.listarClientes());
    }
          
    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
