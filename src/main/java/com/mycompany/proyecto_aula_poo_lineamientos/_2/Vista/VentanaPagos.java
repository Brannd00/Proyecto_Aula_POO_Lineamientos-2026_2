/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_aula_poo_lineamientos._2.Vista;

import com.mycompany.proyecto_aula_poo_lineamientos._2.Controlador.BarberiaControlador;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.Cita;
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.Pago;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author brann
 */
public class VentanaPagos extends JPanel{
    
     private static final Color MORADO = new Color(0x5B3FA6);

    private static final Locale LOCALE_CO =
            Locale.forLanguageTag("es-CO");

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("h:mm a", LOCALE_CO);

    private final BarberiaControlador controlador;

    private final DefaultTableModel modeloTabla =
            new DefaultTableModel(
                    new Object[]{
                        "ID Cita",
                        "Cliente",
                        "Barbero",
                        "Fecha",
                        "Hora",
                        "Total"
                    }, 0) {

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tablaCitas = new JTable(modeloTabla);

    private final JComboBox<String> comboMetodo =
            new JComboBox<>(new String[]{
                "Efectivo",
                "Transferencia",
                "Tarjeta"
            });

    private final JLabel lblTotal = new JLabel("Total: $0");

    private final JButton btnRegistrar =
            new JButton("Registrar pago");

    private final JButton btnComprobante =
            new JButton("Generar comprobante");

    private final JButton btnActualizar =
            new JButton("Actualizar citas");

    public VentanaPagos(BarberiaControlador controlador) {

        super(new BorderLayout(10, 10));

        this.controlador = controlador;

        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        conectarEventos();

        cargarCitas();
    }

    

    private JPanel crearEncabezado() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Gestión de pagos");

        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setForeground(MORADO);

        JLabel descripcion = new JLabel(
                "Selecciona una cita para consultar su valor y registrar el pago.");

        descripcion.setForeground(Color.GRAY);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 5));
        textos.setOpaque(false);

        textos.add(titulo);
        textos.add(descripcion);

        panel.add(textos, BorderLayout.CENTER);

        return panel;
    }


    private JScrollPane crearTabla() {

        tablaCitas.setRowHeight(30);

        tablaCitas.setFont(
                new Font("Arial", Font.PLAIN, 13));

        tablaCitas.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        tablaCitas.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tablaCitas);

        scroll.setBorder(BorderFactory.createTitledBorder(
                "Citas registradas"));

        return scroll;
    }


    private JPanel crearPanelInferior() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel informacion = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 8));

        lblTotal.setFont(
                new Font("Arial", Font.BOLD, 17));

        lblTotal.setForeground(MORADO);

        informacion.add(lblTotal);

        JPanel controles = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 8));

        controles.add(new JLabel("Método de pago:"));
        controles.add(comboMetodo);
        controles.add(btnRegistrar);
        controles.add(btnComprobante);
        controles.add(btnActualizar);

        btnRegistrar.setBackground(MORADO);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFocusPainted(false);

        panel.add(informacion, BorderLayout.NORTH);
        panel.add(controles, BorderLayout.CENTER);

        return panel;
    }


    public void cargarCitas() {

        modeloTabla.setRowCount(0);

        List<Cita> citas = controlador.listarCitas();

        for (Cita c : citas) {

            modeloTabla.addRow(new Object[]{
                c.getId(),
                c.getCliente().getNombre(),
                c.getBarbero().getNombre(),
                c.getFecha(),
                c.getHora().format(FORMATO_HORA),
                dinero(controlador.calcularTotalCita(c.getId()))
            });
        }

        lblTotal.setText("Selecciona una cita para consultar su total.");
    }


    private void conectarEventos() {

        tablaCitas.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                actualizarTotal();
            }
        });

        btnRegistrar.addActionListener(e -> registrarPago());

        btnComprobante.addActionListener(e -> mostrarComprobante());

        btnActualizar.addActionListener(e -> cargarCitas());
    }


    private void actualizarTotal() {

        int fila = tablaCitas.getSelectedRow();

        if (fila == -1) {

            lblTotal.setText("Selecciona una cita para consultar su total.");

            return;
        }

        int idCita = (int) modeloTabla.getValueAt(fila, 0);

        double total = controlador.calcularTotalCita(idCita);

        lblTotal.setText("Total a pagar: " + dinero(total));
    }


    private void registrarPago() {

        int fila = tablaCitas.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(this,"Selecciona una cita de la tabla.","Selección requerida",JOptionPane.WARNING_MESSAGE);

            return;
        }

        int idCita = (int) modeloTabla.getValueAt(fila, 0);

        String metodo = (String) comboMetodo.getSelectedItem();

        if (metodo == null) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas registrar el pago de esta cita?\n\n"
                + "Cita: #" + idCita + "\n"
                + "Cliente: " + modeloTabla.getValueAt(fila, 1) + "\n"
                + "Total: " + dinero(
                        controlador.calcularTotalCita(idCita)) + "\n"
                + "Metdo: " + metodo,
                "Confirmar pago",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            Pago pago = controlador.registrarPago(idCita, metodo);

            JOptionPane.showMessageDialog(this,
                    "El pago se registro correctamente.\n"
                    + "Número de pago: #" + pago.getId(),
                    "Pago exitoso",
                    JOptionPane.INFORMATION_MESSAGE);

            mostrarComprobante(pago.getId());

        } catch (IllegalArgumentException | IllegalStateException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "No se pudo registrar el pago",
                    JOptionPane.WARNING_MESSAGE);
        }
    }


    private void mostrarComprobante() {

        int fila = tablaCitas.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(this,
                    "Selecciona una cita.",
                    "Selección requerida",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        JOptionPane.showMessageDialog(this,
                "Para generar un comprobante debes registrar el pago "
                + "de la cita seleccionada.",
                "Comprobante",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarComprobante(int idPago) {

        try {

            String comprobante =
                    controlador.generarComprobante(idPago);

            JTextArea area = new JTextArea(comprobante);

            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));

            area.setBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JScrollPane scroll = new JScrollPane(area);

            scroll.setPreferredSize(
                    new java.awt.Dimension(450, 350));

            JOptionPane.showMessageDialog(this,
                    scroll,
                    "Comprobante de pago #" + idPago,
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error al generar comprobante",
                    JOptionPane.WARNING_MESSAGE);
        }
    }


    private String dinero(double valor) {

        return String.format(LOCALE_CO, "$%,.0f", valor);
    }


    public void refrescar() {

        cargarCitas();
    }
}
