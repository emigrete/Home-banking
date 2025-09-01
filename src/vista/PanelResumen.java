package vista;

// Importa servicios y modelos necesarios
import Servicio.MovimientoServicioImpl;
import Servicio.MovimientoServicio;
import excepciones.CuentaException;
import modelo.Movimiento;
import modelo.Usuario;
import modelo.Cuenta;
import Servicio.CuentaServicioImpl;
import Servicio.CuentaServicio;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelResumen extends JPanel {

    // Servicios para obtener cuentas y movimientos
    private MovimientoServicio movimientoServicio = new MovimientoServicioImpl();
    private CuentaServicio cuentaServicio = new CuentaServicioImpl();

    // Tabla que muestra los movimientos
    private JTable tabla;
    private DefaultTableModel modelo;

    // Ventana principal
    private JFrame ventana;

    // Constructor principal del panel
    public PanelResumen(JFrame ventana, Usuario usuario) {
        this.ventana = ventana;

        setLayout(new BorderLayout()); // Usa BorderLayout para distribuir componentes

        // Crea la tabla con columnas: fecha, descripcion, monto
        modelo = new DefaultTableModel(new String[]{"Fecha", "Descripcion", "Monto"}, 0);
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla); // Scroll para la tabla

        // Boton para volver al panel de cuentas
        JButton botonVolver = new JButton("Volver");
        botonVolver.addActionListener(e -> {
            ventana.getContentPane().removeAll();
            ventana.getContentPane().add(new PanelCuenta(ventana, usuario));
            ventana.revalidate();
            ventana.repaint();
        });

        // Agrega componentes al panel
        add(new JLabel("Resumen de movimientos", SwingConstants.CENTER), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(botonVolver, BorderLayout.SOUTH);

        // Carga los movimientos desde la base
        cargarMovimientos(usuario);
    }

    // Metodo que carga los movimientos del usuario en la tabla
    private void cargarMovimientos(Usuario usuario) {
        modelo.setRowCount(0); // Limpia la tabla

        try {
            // Obtiene todas las cuentas del usuario
            List<Cuenta> cuentas = cuentaServicio.obtenerCuentasDeUsuario(usuario.getId());

            // Por cada cuenta, obtiene y agrega sus movimientos
            for (Cuenta cuenta : cuentas) {
                List<Movimiento> movimientos = movimientoServicio.obtenerMovimientos(cuenta.getId());
                for (Movimiento m : movimientos) {
                    modelo.addRow(new Object[]{
                            m.getFecha(),       // Fecha del movimiento
                            m.getDescripcion(), // Descripcion (transferencia, ingreso, etc.)
                            m.getMonto()        // Monto (+ o -)
                    });
                }
            }

        } catch (CuentaException e) {
            // Muestra mensaje de error si falla el acceso
            JOptionPane.showMessageDialog(this, "❌ " + e.getMessage());
        }
    }
}
