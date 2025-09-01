package vista;

// Importa modelos, servicio y excepciones
import modelo.Cuenta;
import modelo.Usuario;
import Servicio.CuentaServicio;
import Servicio.CuentaServicioImpl;
import excepciones.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelCuenta extends JPanel {

    // Servicio que maneja las operaciones sobre cuentas
    private CuentaServicio cuentaServicio = new CuentaServicioImpl();

    // Componentes visuales
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    // Usuario actual logueado y ventana principal
    private Usuario usuarioActual;
    private JFrame ventana;

    // Constructor: inicializa todo el panel
    public PanelCuenta(JFrame ventana, Usuario usuario) {
        this.ventana = ventana;
        this.usuarioActual = usuario;
        setLayout(new BorderLayout()); // Layout con secciones norte, centro, sur

        // ---------------------
        // BOTONES DE NAVEGACION
        // ---------------------
        JButton botonTransferencias = new JButton("Ir a Transferencias");
        JButton botonTarjetas = new JButton("Ir a Tarjetas");
        JButton botonResumen = new JButton("Ver resumen");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.add(botonTransferencias);
        panelBotones.add(botonTarjetas);
        panelBotones.add(botonResumen);

        // ---------------------
        // TABLA DE CUENTAS
        // ---------------------
        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Alias", "Tipo", "Saldo", "CBU"}, 0
        );

        tabla = new JTable(modeloTabla); // Crea la tabla con el modelo
        tabla.setFillsViewportHeight(true); // Llena toda la altura del scroll
        JScrollPane scroll = new JScrollPane(tabla); // Scroll para tabla

        // Agrega al panel
        add(panelBotones, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // ---------------------
        // BOTON CERRAR SESION
        // ---------------------
        JButton botonCerrarSesion = new JButton("Cerrar sesion");
        botonCerrarSesion.addActionListener(e -> {
            ventana.setContentPane(new LoginPanel(ventana)); // Vuelve al login
            ventana.revalidate();
        });
        add(botonCerrarSesion, BorderLayout.SOUTH);

        // ---------------------
        // ACCIONES DE NAVEGACION
        // ---------------------

        // Ir al panel de tarjetas
        botonTarjetas.addActionListener(e -> {
            ventana.getContentPane().removeAll();
            ventana.getContentPane().add(new PanelTarjeta(ventana, usuarioActual));
            ventana.revalidate();
            ventana.repaint();
        });

        // Ir al panel de resumen
        botonResumen.addActionListener(e -> {
            ventana.getContentPane().removeAll();
            ventana.getContentPane().add(new PanelResumen(ventana, usuarioActual));
            ventana.revalidate();
            ventana.repaint();
        });

        // Ir al panel de transferencias
        botonTransferencias.addActionListener(e -> {
            ventana.getContentPane().removeAll();
            ventana.getContentPane().add(new PanelTransferencia(ventana, usuarioActual));
            ventana.revalidate();
            ventana.repaint();
        });

        // Carga inicial de la tabla con las cuentas del usuario
        actualizarTabla();
    }

    // Metodo para cargar las cuentas en la tabla
    private void actualizarTabla() {
        modeloTabla.setRowCount(0); // Limpia las filas

        try {
            // Obtiene las cuentas del usuario desde el servicio
            List<Cuenta> cuentas = cuentaServicio.obtenerCuentasDeUsuario(usuarioActual.getId());

            // Agrega cada cuenta como una fila en la tabla
            for (Cuenta c : cuentas) {
                modeloTabla.addRow(new Object[]{
                        c.getId(),
                        c.getAlias(),
                        c.getTipoCuenta(),
                        c.getSaldo(),
                        c.getCbu()
                });
            }

        } catch (CuentaException e) {
            // Muestra error si no se pueden cargar las cuentas
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al cargar cuentas", JOptionPane.ERROR_MESSAGE);
        }
    }
}
