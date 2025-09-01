package vista;

// Modelos y servicios
import modelo.Usuario;
import modelo.TipoUsuario;
import Servicio.UsuarioServicioImpl;
import Servicio.UsuarioServicio;
import excepciones.*;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    // Componentes del formulario
    private JTextField campoUsuario;
    private JPasswordField campoContrasena;
    private JButton botonIngresar;

    // Servicio para autenticacion
    private UsuarioServicio usuarioServicio = new UsuarioServicioImpl();

    // Constructor: configura el layout y los componentes
    public LoginPanel(JFrame ventana) {
        setLayout(new GridBagLayout()); // Layout flexible por celdas
        GridBagConstraints c = new GridBagConstraints(); // Controla la ubicacion de cada componente

        // Etiquetas y campos de entrada
        JLabel etiquetaUsuario = new JLabel("Usuario:");
        JLabel etiquetaContrasena = new JLabel("Contraseña:");
        campoUsuario = new JTextField(15);
        campoContrasena = new JPasswordField(15);
        botonIngresar = new JButton("Ingresar");

        // Espaciado entre componentes
        c.insets = new Insets(5, 5, 5, 5);

        // Primera fila: Usuario
        c.gridx = 0; c.gridy = 0;
        add(etiquetaUsuario, c);
        c.gridx = 1;
        add(campoUsuario, c);

        // Segunda fila: Contraseña
        c.gridx = 0; c.gridy = 1;
        add(etiquetaContrasena, c);
        c.gridx = 1;
        add(campoContrasena, c);

        // Tercera fila: Boton Ingresar (centrado en 2 columnas)
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        add(botonIngresar, c);

        // Accion del boton Ingresar
        botonIngresar.addActionListener(e -> validarCredenciales(ventana));
    }

    // Metodo privado que valida las credenciales ingresadas
    private void validarCredenciales(JFrame ventana) {
        String nombre = campoUsuario.getText().trim();
        String contrasena = new String(campoContrasena.getPassword()).trim();

        // Si algun campo esta vacio, se muestra advertencia
        if (nombre.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes completar todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Intenta autenticar usando el servicio
            Usuario usuario = usuarioServicio.autenticar(nombre, contrasena);

            // Muestra mensaje de bienvenida
            JOptionPane.showMessageDialog(this, "Bienvenido, " + usuario.getNombre());

            // Limpia la ventana y redirige al panel correspondiente
            ventana.getContentPane().removeAll();

            if (usuario.getTipo() == TipoUsuario.ADMIN) {
                // Si es admin, lo manda al panel de administracion
                ventana.getContentPane().add(new PanelAdministrador(ventana, usuario));
            } else {
                // Si es cliente, lo manda al panel de cuentas
                ventana.getContentPane().add(new PanelCuenta(ventana, usuario));
            }

            ventana.revalidate(); // Recalcula el layout
            ventana.repaint();    // Redibuja

        } catch (CuentaNoEncontradaException ex) {
            // Error de autenticacion (usuario o clave incorrecta)
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de autenticacion", JOptionPane.ERROR_MESSAGE);
        } catch (UsuarioException ex) {
            // Error de conexion o acceso a base de datos
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de conexion", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            // Cualquier otro error inesperado
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error inesperado al intentar iniciar sesion.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
