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
import com.mycompany.proyecto_aula_poo_lineamientos._2.Modelo.EstadoCita;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelReportes extends JPanel {

    private final BarberiaControlador controlador;

    private final JTextField txtInicio = new JTextField(
            LocalDate.now().withDayOfMonth(1).toString());

    private final JTextField txtFin = new JTextField(
            LocalDate.now().toString());

    private final JLabel lblIngresos = new JLabel("$0");
    private final JLabel lblComisiones = new JLabel("$0");
    private final JLabel lblCitas = new JLabel("0");
    private final JLabel lblEstado = new JLabel("Seleccione un periodo.");

    private final JButton btnGenerar = new JButton("Generar reportes");
    private final JButton btnLimpiar = new JButton("Limpiar");

    private final JProgressBar progreso = new JProgressBar();

    private final DefaultTableModel modeloTabla =
            new DefaultTableModel(
                    new String[]{"ID", "Barbero", "Comisión"}, 0) {

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };

    private final JTable tabla = new JTable(modeloTabla);

    public PanelReportes(BarberiaControlador controlador) {

        this.controlador = controlador;

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        add(crearFiltros(), BorderLayout.NORTH);
        add(crearResultados(), BorderLayout.CENTER);
        add(crearEstado(), BorderLayout.SOUTH);
    }

    // FORMULARIO DE FECHAS

    private JPanel crearFiltros() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.setBorder(
                BorderFactory.createTitledBorder("Periodo del reporte"));

        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 8));

        campos.add(new JLabel("Fecha inicial (AAAA-MM-DD):"));
        campos.add(new JLabel("Fecha final (AAAA-MM-DD):"));

        campos.add(txtInicio);
        campos.add(txtFin);

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 8));

        btnGenerar.addActionListener(e -> generarReportes());
        btnLimpiar.addActionListener(e -> limpiar());

        botones.add(btnGenerar);
        botones.add(btnLimpiar);

        panel.add(campos, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        return panel;
    }

    // PANEL DE RESULTADOS

    private JPanel crearResultados() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel resumen = new JPanel(new GridLayout(1, 3, 10, 10));

        resumen.add(crearTarjeta("Ingresos totales", lblIngresos));
        resumen.add(crearTarjeta("Comisiones totales", lblComisiones));
        resumen.add(crearTarjeta("Citas atendidas", lblCitas));

        tabla.setRowHeight(28);
        tabla.getTableHeader().setReorderingAllowed(false);

        JPanel panelTabla = new JPanel(new BorderLayout());

        panelTabla.setBorder(
                BorderFactory.createTitledBorder(
                        "Comisiones por barbero"));

        panelTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);

        panel.add(resumen, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);

        return panel;
    }

    // TARJETAS DE ESTADISTICAS

    private JPanel crearTarjeta(String titulo, JLabel valor) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder(titulo));

        valor.setHorizontalAlignment(SwingConstants.CENTER);

        valor.setFont(new Font("SansSerif", Font.BOLD, 22));

        valor.setForeground(new Color(91, 63, 166));

        panel.add(valor, BorderLayout.CENTER);

        return panel;
    }

    // BARRA DE PROGRESO

    private JPanel crearEstado() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        progreso.setVisible(false);

        panel.add(lblEstado, BorderLayout.NORTH);
        panel.add(progreso, BorderLayout.SOUTH);

        return panel;
    }

    // GENERAR REPORTES

    private void generarReportes() {

        try {

            LocalDate inicio =
                    LocalDate.parse(txtInicio.getText().trim());

            LocalDate fin =
                    LocalDate.parse(txtFin.getText().trim());

            if (inicio.isAfter(fin)) {

                throw new IllegalArgumentException(
                        "La fecha inicial no puede ser posterior a la final.");
            }

            bloquearControles(true);

            lblEstado.setText("Generando reportes concurrentes...");

            long tiempoInicio = System.currentTimeMillis();

            SwingWorker<Void, Void> trabajador =
                    new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground()
                        throws InterruptedException {

                    controlador.generarReportes(inicio, fin);

                    return null;
                }

                @Override
                protected void done() {

                    try {

                        get();

                        mostrarResultados(inicio, fin);

                        long tiempoFin = System.currentTimeMillis();

                        long duracion = tiempoFin - tiempoInicio;

                        lblEstado.setText(
                                "Reportes finalizados. Tiempo: "
                                + duracion + " ms");

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        mostrarError("El proceso fue interrumpido.");

                        lblEstado.setText("Proceso interrumpido.");

                    } catch (ExecutionException e) {

                        mostrarError(
                                e.getCause().getMessage());

                        lblEstado.setText("Error al generar reportes.");

                    } catch (RuntimeException e) {

                        mostrarError(e.getMessage());

                        lblEstado.setText("Error al mostrar resultados.");

                    } finally {

                        bloquearControles(false);
                    }
                }
            };

            trabajador.execute();

        } catch (DateTimeParseException e) {

            mostrarError("Ingrese las fechas en formato AAAA-MM-DD.");

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());
        }
    }

    // MOSTRAR RESULTADOS

    private void mostrarResultados(LocalDate inicio, LocalDate fin) {

        double ingresos =
                controlador.consultarIngresosPorPeriodo(inicio, fin);

        double totalComisiones = 0;

        int citasAtendidas = 0;

        modeloTabla.setRowCount(0);

        for (Barbero b : controlador.listarBarberos()) {

            double comision =
                    controlador.calcularComisionBarbero(
                            b.getId(), inicio, fin);

            totalComisiones += comision;

            modeloTabla.addRow(new Object[]{
                b.getId(),
                b.getNombre(),
                formatoDinero(comision)
            });
        }

        for (Cita cita : controlador.listarCitas()) {

            if (cita.getEstado() == EstadoCita.ATENDIDA
                    && !cita.getFecha().isBefore(inicio)
                    && !cita.getFecha().isAfter(fin)) {

                citasAtendidas++;
            }
        }

        lblIngresos.setText(formatoDinero(ingresos));

        lblComisiones.setText(formatoDinero(totalComisiones));

        lblCitas.setText(String.valueOf(citasAtendidas));
    }

    // BLOQUEAR CONTROLES DURANTE EL PROCESAMIENTO

    private void bloquearControles(boolean ocupado) {

        btnGenerar.setEnabled(!ocupado);
        btnLimpiar.setEnabled(!ocupado);

        txtInicio.setEnabled(!ocupado);
        txtFin.setEnabled(!ocupado);

        progreso.setVisible(ocupado);
        progreso.setIndeterminate(ocupado);
    }

    // FORMATO MONETARIO

    private String formatoDinero(double valor) {

        return String.format(
                java.util.Locale.forLanguageTag("es-CO"),
                "$%,.0f", valor);
    }

    // LIMPIAR RESULTADOS

    private void limpiar() {

        modeloTabla.setRowCount(0);

        lblIngresos.setText("$0");
        lblComisiones.setText("$0");
        lblCitas.setText("0");

        txtInicio.setText(
                LocalDate.now().withDayOfMonth(1).toString());

        txtFin.setText(LocalDate.now().toString());

        lblEstado.setText("Seleccione un periodo.");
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

