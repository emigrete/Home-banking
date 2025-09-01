package vista;

import modelo.*;
import Servicio.*;
import excepciones.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class PanelMovimientosTarjeta extends JPanel {

    private MovimientoTarjetaServicio movimientoServicio = new MovimientoTarjetaServicioImpl();
    private TarjetaServicio tarjetaServicio = new TarjetaServicioImpl();
    private Usuario usuario;

    private JComboBox<Tarjeta> comboTarjetas;
    private JTextField campoDescripcion;
    private JTextField campoMonto;

    private JComboBox<Integer> comboMes;
    private JComboBox<Integer> comboAnio;

    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PanelMovimientosTarjeta(Usuario usuario) {
        this.usuario = usuario;
        setLayout(new BorderLayout());

        // ------------------------------
        // Panel superior: Registrar movimiento
        // ------------------------------
        JPanel panelFormulario = new JPanel(new GridLayout(4, 2, 10, 10));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Registrar Movimiento"));

        comboTarjetas = new JComboBox<>();
        campoDescripcion = new JTextField();
        campoMonto = new JTextField();
        JButton botonAgregar = new JButton("Registrar");

        panelFormulario.add(new JLabel("Tarjeta:"));
        panelFormulario.add(comboTarjetas);
        panelFormulario.add(new JLabel("Descripción:"));
        panelFormulario.add(campoDescripcion);
        panelFormulario.add(new JLabel("Monto:"));
        panelFormulario.add(campoMonto);
        panelFormulario.add(new JLabel());
        panelFormulario.add(botonAgregar);

        add(panelFormulario, BorderLayout.NORTH);

        // ------------------------------
        // Panel medio: Filtro por mes y año
        // ------------------------------
        JPanel panelFiltros = new JPanel();

        comboMes = new JComboBox<>();
        comboAnio = new JComboBox<>();

        for (int m = 1; m <= 12; m++) comboMes.addItem(m);
        for (int y = 2020; y <= 2030; y++) comboAnio.addItem(y);

        JButton botonFiltrar = new JButton("Ver Resumen");

        panelFiltros.add(new JLabel("Mes:"));
        panelFiltros.add(comboMes);
        panelFiltros.add(new JLabel("Año:"));
        panelFiltros.add(comboAnio);
        panelFiltros.add(botonFiltrar);

        add(panelFiltros, BorderLayout.CENTER);

        // ------------------------------
        // Tabla inferior: resumen movimientos
        // ------------------------------
        modeloTabla = new DefaultTableModel(new String[]{"Fecha", "Descripción", "Monto"}, 0);
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.SOUTH);

        // ------------------------------
        // Carga inicial de tarjetas
        // ------------------------------
        cargarTarjetas();

        // Acciones de botones
        botonAgregar.addActionListener(e -> registrarMovimiento());
        botonFiltrar.addActionListener(e -> filtrarResumen());
    }

    private void cargarTarjetas() {
        comboTarjetas.removeAllItems();
        try {
            List<Tarjeta> tarjetas = tarjetaServicio.obtenerTarjetasDeUsuario(usuario.getId());
            for (Tarjeta t : tarjetas) {
                comboTarjetas.addItem(t);
            }
        } catch (TarjetaException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar tarjetas");
        }

        // Mostrar número en vez de modelo.toString()
        comboTarjetas.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Tarjeta) {
                    setText(((Tarjeta) value).getNumero());
                }
                return this;
            }
        });
    }

    private void registrarMovimiento() {
        Tarjeta tarjeta = (Tarjeta) comboTarjetas.getSelectedItem();
        String descripcion = campoDescripcion.getText().trim();
        String montoStr = campoMonto.getText().trim();

        if (tarjeta == null || descripcion.isEmpty() || montoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos");
            return;
        }

        try {
            double monto = Double.parseDouble(montoStr);
            MovimientoTarjeta mov = new MovimientoTarjeta();
            mov.setTarjeta(tarjeta);
            mov.setDescripcion(descripcion);
            mov.setMonto(monto);
            mov.setFecha(LocalDateTime.now());

            movimientoServicio.registrarMovimiento(mov);
            JOptionPane.showMessageDialog(this, "Movimiento registrado");
            campoDescripcion.setText("");
            campoMonto.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    private void filtrarResumen() {
        Tarjeta tarjeta = (Tarjeta) comboTarjetas.getSelectedItem();
        int mes = (int) comboMes.getSelectedItem();
        int anio = (int) comboAnio.getSelectedItem();

        modeloTabla.setRowCount(0); // Limpia la tabla

        try {
            List<MovimientoTarjeta> lista = movimientoServicio.obtenerMovimientosDeTarjetaPorMes(tarjeta.getId(), anio, mes);
            for (MovimientoTarjeta m : lista) { // : para el bucle de cada elm de lista
                modeloTabla.addRow(new Object[]{
                        m.getFecha(),
                        m.getDescripcion(),
                        m.getMonto()
                });
            }
        } catch (TarjetaException e) {
            JOptionPane.showMessageDialog(this, "Error al filtrar movimientos: " + e.getMessage());
        }
    }
}
