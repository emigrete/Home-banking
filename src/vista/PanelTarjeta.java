package vista;

// Importa clases necesarias
import modelo.Tarjeta;
import modelo.Usuario;
import Servicio.TarjetaServicioImpl;
import Servicio.TarjetaServicio;
import excepciones.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelTarjeta extends JPanel {

    // Servicio que permite obtener las tarjetas del usuario
    private TarjetaServicio tarjetaServicio = new TarjetaServicioImpl();

    // Componentes graficos
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    // Datos del usuario y ventana principal
    private Usuario usuarioActual;
    private JFrame ventana;

    // Constructor del panel
    public PanelTarjeta(JFrame ventana, Usuario usuario) {
        this.ventana = ventana;
        this.usuarioActual = usuario;

        setLayout(new BorderLayout()); // Distribuye los componentes

        // Boton para volver al menu anterior
        JButton botonVolver = new JButton("Volver");

        // Modelo de la tabla con columnas fijas: ID, numero, disponible, saldo a pagar
        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Numero", "Disponible", "Saldo a Pagar"}, 0
        );

        // Tabla para mostrar las tarjetas
        tabla = new JTable(modeloTabla);
        tabla.setFillsViewportHeight(true); // Llena el alto disponible

        // Agrega la tabla con scroll al centro del panel
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Panel inferior con el boton de volver
        JPanel panelAbajo = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelAbajo.add(botonVolver);
        add(panelAbajo, BorderLayout.SOUTH);

        // Accion del boton volver: vuelve al panel de cuentas
        botonVolver.addActionListener(e -> {
            ventana.getContentPane().removeAll();
            ventana.getContentPane().add(new PanelCuenta(ventana, usuarioActual));
            ventana.revalidate();
            ventana.repaint();
        });

        // Carga las tarjetas al iniciar
        actualizarTabla();
    }

    // Metodo que consulta las tarjetas del usuario y actualiza la tabla
    private void actualizarTabla() {
        modeloTabla.setRowCount(0); // Limpia la tabla

        try {
            // Pide las tarjetas del usuario al servicio
            List<Tarjeta> tarjetas = tarjetaServicio.obtenerTarjetasDeUsuario(usuarioActual.getId());

            // Agrega cada tarjeta como una fila en la tabla
            for (Tarjeta t : tarjetas) {
                modeloTabla.addRow(new Object[]{
                        t.getId(),            // ID unico
                        t.getNumero(),        // Numero de la tarjeta
                        t.getDisponible(),    // Monto disponible
                        t.getSaldoAPagar()    // Saldo pendiente
                });
            }

        } catch (TarjetaException e) {
            // Muestra error si no se pudieron obtener las tarjetas
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al cargar tarjetas", JOptionPane.ERROR_MESSAGE);
        }
    }
}
