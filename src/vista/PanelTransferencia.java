package vista;

// Importa clases necesarias
import Servicio.CuentaServicioImpl;
import Servicio.CuentaServicio;
import Servicio.TransferenciaServicioImpl;
import Servicio.TransferenciaServicio;
import excepciones.*;
import modelo.Cuenta;
import modelo.Usuario;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PanelTransferencia extends JPanel {

    // Componentes visuales
    private JComboBox<String> comboCuentaOrigen; // Desplegable para elegir cuenta origen
    private JTextField campoCuentaDestino;       // Campo para ingresar ID de cuenta destino
    private JTextField campoMonto;               // Campo para ingresar monto a transferir
    private JButton botonTransferir;             // Boton para ejecutar la transferencia
    private JButton botonVolver = new JButton("Volver"); // Boton para volver

    // Servicios necesarios para cuentas y transferencias
    private TransferenciaServicio transferenciaServicio = new TransferenciaServicioImpl();
    private CuentaServicio cuentaServicio = new CuentaServicioImpl();

    // Mapa que asocia la descripcion visible del combo con la instancia de Cuenta real
    private Map<String, Cuenta> cuentasMap = new HashMap<>();

    // Constructor
    public PanelTransferencia(JFrame ventana, Usuario usuarioActual) {
        setLayout(new GridBagLayout()); // Usa layout con grilla flexible
        GridBagConstraints c = new GridBagConstraints(); // Restricciones para el layout

        // Etiquetas
        JLabel lblCuentaOrigen = new JLabel("Seleccionar cuenta origen:");
        JLabel lblCuentaDestino = new JLabel("Cuenta destino (ID):");
        JLabel lblMonto = new JLabel("Monto a transferir:");

        // Inicializacion de campos
        comboCuentaOrigen = new JComboBox<>();
        campoCuentaDestino = new JTextField(10);
        campoMonto = new JTextField(10);
        botonTransferir = new JButton("Transferir");

        // Carga las cuentas del usuario logueado en el combo
        try {
            List<Cuenta> cuentas = cuentaServicio.obtenerCuentasDeUsuario(usuarioActual.getId());
            for (Cuenta cuenta : cuentas) {
                // Texto descriptivo para mostrar en el combo
                String descripcion = "Alias: " + cuenta.getAlias() +
                        " | Saldo: $" + String.format("%.2f", cuenta.getSaldo()) +
                        " | ID: " + cuenta.getId();
                comboCuentaOrigen.addItem(descripcion);
                cuentasMap.put(descripcion, cuenta); // Guarda la relacion en el mapa
            }
        } catch (CuentaException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar cuentas del usuario", "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Posicionamiento de los componentes con GridBagConstraints
        c.insets = new Insets(10, 10, 10, 10); // Margenes

        c.gridx = 0; c.gridy = 0;
        add(lblCuentaOrigen, c);
        c.gridx = 1;
        add(comboCuentaOrigen, c);

        c.gridx = 0; c.gridy = 1;
        add(lblCuentaDestino, c);
        c.gridx = 1;
        add(campoCuentaDestino, c);

        c.gridx = 0; c.gridy = 2;
        add(lblMonto, c);
        c.gridx = 1;
        add(campoMonto, c);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        add(botonTransferir, c);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        add(botonVolver, c);

        // Accion para ejecutar la transferencia
        botonTransferir.addActionListener(e -> ejecutarTransferencia());

        // Accion para volver al panel anterior (PanelCuenta)
        botonVolver.addActionListener(e -> {
            ventana.getContentPane().removeAll();
            ventana.getContentPane().add(new PanelCuenta(ventana, usuarioActual));
            ventana.revalidate();
            ventana.repaint();
        });
    }

    // Metodo que realiza la logica de la transferencia
    private void ejecutarTransferencia() {
        try {
            // Obtener la cuenta origen desde el combo
            String seleccion = (String) comboCuentaOrigen.getSelectedItem();
            Cuenta cuentaOrigen = cuentasMap.get(seleccion);

            // Obtener ID de cuenta destino y monto ingresado
            int idDestino = Integer.parseInt(campoCuentaDestino.getText().trim());
            double monto = Double.parseDouble(campoMonto.getText().trim());

            // Validaciones basicas
            if (cuentaOrigen == null) {
                JOptionPane.showMessageDialog(this, "Selecciona una cuenta de origen valida", "Cuenta invalida", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (cuentaOrigen.getId() == idDestino) {
                throw new CuentaException("No podes transferirte a la misma cuenta.");
            }

            // Debug por consola (opcional)
            System.out.println(">> Transferencia:");
            System.out.println("Origen: " + cuentaOrigen.getId());
            System.out.println("Destino: " + idDestino);
            System.out.println("Monto: " + monto);

            // Ejecuta la transferencia usando el servicio
            transferenciaServicio.realizarTransferencia(cuentaOrigen.getId(), idDestino, monto);

            // Mensaje de exito
            JOptionPane.showMessageDialog(this, "Transferencia realizada con exito");

            // Limpia los campos
            campoCuentaDestino.setText("");
            campoMonto.setText("");

        } catch (NumberFormatException ex) {
            // Si no se ingresa un numero valido
            JOptionPane.showMessageDialog(this, "ID y monto deben ser numericos", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (SaldoInvalidoException | CuentaNoEncontradaException ex) {
            // Errores especificos de negocio
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transferencia invalida", JOptionPane.WARNING_MESSAGE);
        } catch (CuentaException ex) {
            // Otros errores relacionados a cuentas
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en la transferencia", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            // Errores inesperados
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error inesperado", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
