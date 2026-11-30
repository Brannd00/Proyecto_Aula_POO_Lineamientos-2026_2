/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_aula_poo_lineamientos._2.Vista;

/**
 *
 * @author juan_
 */

import com.mycompany.proyecto_aula_poo_lineamientos._2.Controlador.BarberiaControlador;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.Barbero;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.Cita;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.DetalleCita;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.EstadoCita;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DateTimeException;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelAgenda extends JPanel {

    private final BarberiaControlador controlador;

    private final JTextField txtFecha =
            new JTextField(LocalDate.now().toString(), 10);

    private final JComboBox<String> cmbBarberos =
            new JComboBox<>();

    private final JComboBox<String> cmbEstado =
            new JComboBox<>(new String[]{
                "Todos", "PENDIENTE", "ATENDIDA", "CANCELADA"
            });

    private List<Barbero> barberos = new ArrayList<>();

    private final DefaultTableModel modeloTabla =
            new DefaultTableModel(
                    new String[]{
                        "ID", "Fecha", "Hora", "Cliente",
                        "Barbero", "Estado", "Total"
                    }, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modeloTabla);

    public PanelAgenda(BarberiaControlador controlador) {

        this.controlador = controlador;

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        add(crearFiltros(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearBotones(), BorderLayout.SOUTH);

        refrescar();
    }

    // FILTROS DE BUSQUEDA

    private JPanel crearFiltros() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.setBorder(
                BorderFactory.createTitledBorder("Consultar agenda"));

        JPanel campos = new JPanel(new GridLayout(2, 3, 8, 8));

        campos.add(new JLabel("Fecha (AAAA-MM-DD):"));
        campos.add(new JLabel("Barbero:"));
        campos.add(new JLabel("Estado:"));

        campos.add(txtFecha);
        campos.add(cmbBarberos);
        campos.add(cmbEstado);

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 8));

        JButton btnConsultar = new JButton("Consultar agenda");
        JButton btnTodos = new JButton("Ver todas las citas");

        btnConsultar.addActionListener(e -> consultarAgenda());
        btnTodos.addActionListener(e -> refrescar());

        botones.add(btnConsultar);
        botones.add(btnTodos);

        panel.add(campos, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        return panel;
    }

    // TABLA DE CITAS

    private JScrollPane crearTabla() {

        tabla.setRowHeight(28);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        return new JScrollPane(tabla);
    }

    // BOTONES DE OPERACIONES

    private JPanel crearBotones() {

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));

        JButton btnDetalles = new JButton("Ver detalles");
        JButton btnReprogramar = new JButton("Reprogramar cita");
        JButton btnFinalizar = new JButton("Finalizar cita");
        JButton btnCancelar = new JButton("Cancelar cita");

        btnDetalles.addActionListener(e -> verDetalles());
        btnReprogramar.addActionListener(e -> reprogramarCita());
        btnFinalizar.addActionListener(e -> finalizarCita());
        btnCancelar.addActionListener(e -> cancelarCita());

        panel.add(btnDetalles);
        panel.add(btnReprogramar);
        panel.add(btnFinalizar);
        panel.add(btnCancelar);

        return panel;
    }

    // CARGAR BARBEROS EN EL COMBOBOX

    private void cargarBarberos() {

        barberos = controlador.listarBarberos();

        cmbBarberos.removeAllItems();

        cmbBarberos.addItem("Todos");

        for (Barbero b : barberos) {

            cmbBarberos.addItem(
                    b.getId() + " - " + b.getNombre());
        }
    }

    // CONSULTAR AGENDA SEGUN LOS FILTROS

    private void consultarAgenda() {

        try {

            LocalDate fecha =
                    LocalDate.parse(txtFecha.getText().trim());

            int indice = cmbBarberos.getSelectedIndex();

            String estado =
                    (String) cmbEstado.getSelectedItem();

            List<Cita> resultado = new ArrayList<>();

            for (Cita cita : controlador.listarCitas()) {

                if (!cita.getFecha().equals(fecha)) {
                    continue;
                }

                if (indice > 0) {

                    Barbero barbero = barberos.get(indice - 1);

                    if (cita.getBarbero().getId()
                            != barbero.getId()) {
                        continue;
                    }
                }

                if (!"Todos".equals(estado)
                        && !cita.getEstado().name().equals(estado)) {
                    continue;
                }

                resultado.add(cita);
            }

            cargarTabla(resultado);

            if (resultado.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No se encontraron citas con esos filtros.");
            }

        } catch (DateTimeException e) {

            mostrarError(
                    "Ingrese una fecha válida: AAAA-MM-DD.");
        }
    }

    // CARGAR CITAS EN LA TABLA

    private void cargarTabla(List<Cita> citas) {

        modeloTabla.setRowCount(0);

        List<Cita> ordenadas = new ArrayList<>(citas);

        ordenadas.sort(
                Comparator.comparing(Cita::getFecha)
                        .thenComparing(Cita::getHora));

        for (Cita cita : ordenadas) {

            modeloTabla.addRow(new Object[]{
                cita.getId(),
                cita.getFecha(),
                cita.getHora(),
                cita.getCliente().getNombre(),
                cita.getBarbero().getNombre(),
                cita.getEstado(),
                String.format("$%,.0f", cita.calcularTotal())
            });
        }
    }

    // OBTENER CITA SELECCIONADA

    private Cita obtenerCitaSeleccionada() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una cita de la tabla.");
        }

        int filaModelo = tabla.convertRowIndexToModel(fila);

        int id = (int) modeloTabla.getValueAt(filaModelo, 0);

        for (Cita cita : controlador.listarCitas()) {

            if (cita.getId() == id) {
                return cita;
            }
        }

        throw new IllegalArgumentException(
                "No se encontró la cita seleccionada.");
    }

    // VER DETALLES DE LA CITA

    private void verDetalles() {

        try {

            Cita cita = obtenerCitaSeleccionada();

            StringBuilder datos = new StringBuilder();

            datos.append("ID: ").append(cita.getId());
            datos.append("\nCliente: ")
                    .append(cita.getCliente().getNombre());
            datos.append("\nBarbero: ")
                    .append(cita.getBarbero().getNombre());
            datos.append("\nFecha: ").append(cita.getFecha());
            datos.append("\nHora: ").append(cita.getHora());
            datos.append("\nEstado: ").append(cita.getEstado());

            datos.append("\n\nSERVICIOS:\n");

            for (DetalleCita detalle : cita.getDetalles()) {

                datos.append("- ")
                        .append(detalle.getServicio().getNombre())
                        .append(" x ")
                        .append(detalle.getCantidad())
                        .append(" | $")
                        .append(detalle.calcularSubtotal())
                        .append("\n");
            }

            datos.append("\nDuración: ")
                    .append(cita.calcularDuracionTotal())
                    .append(" minutos");

            datos.append("\nTotal: $")
                    .append(cita.calcularTotal());

            JTextArea area = new JTextArea(
                    datos.toString(), 15, 35);

            area.setEditable(false);

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Detalles de la cita",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());
        }
    }

    // CANCELAR CITA

    private void cancelarCita() {

        try {

            Cita cita = obtenerCitaSeleccionada();

            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro de cancelar esta cita?",
                    "Cancelar cita",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {

                controlador.cancelarCita(cita.getId());

                JOptionPane.showMessageDialog(
                        this, "Cita cancelada correctamente.");

                refrescar();
            }

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarError(e.getMessage());
        }
    }

    // FINALIZAR CITA

    private void finalizarCita() {

        try {

            Cita cita = obtenerCitaSeleccionada();

            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Desea marcar esta cita como atendida?",
                    "Finalizar cita",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {

                controlador.finalizarCita(cita.getId());

                JOptionPane.showMessageDialog(
                        this, "Cita finalizada correctamente.");

                refrescar();
            }

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarError(e.getMessage());
        }
    }

    // REPROGRAMAR CITA

    private void reprogramarCita() {

        try {

            Cita cita = obtenerCitaSeleccionada();

            if (cita.getEstado() != EstadoCita.PENDIENTE) {

                throw new IllegalStateException(
                        "Solo se pueden reprogramar citas pendientes.");
            }

            String textoFecha = JOptionPane.showInputDialog(
                    this,
                    "Nueva fecha (AAAA-MM-DD):",
                    cita.getFecha().toString());

            if (textoFecha == null) {
                return;
            }

            LocalDate nuevaFecha =
                    LocalDate.parse(textoFecha.trim());

            String textoHora = JOptionPane.showInputDialog(
                    this,
                    "Nueva hora (HH:MM):",
                    cita.getHora().toString());

            if (textoHora == null) {
                return;
            }

            LocalTime nuevaHora =
                    LocalTime.parse(textoHora.trim());

            controlador.reprogramarCita(
                    cita.getId(), nuevaFecha, nuevaHora);

            JOptionPane.showMessageDialog(
                    this, "Cita reprogramada correctamente.");

            refrescar();

        } catch (DateTimeException e) {

            mostrarError("La fecha o la hora no son válidas.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarError(e.getMessage());
        }
    }

    // ACTUALIZAR PANTALLA

    public void refrescar() {

        cargarBarberos();

        txtFecha.setText(LocalDate.now().toString());

        cmbEstado.setSelectedIndex(0);

        cargarTabla(controlador.listarCitas());
    }

    // MOSTRAR ERRORES

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
