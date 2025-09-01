package vista;

// Importa componentes de Swing y layout
import javax.swing.*;
import java.awt.*;

// Importa modelo de usuario y su tipo
import modelo.Usuario;
import modelo.TipoUsuario;

// Importa servicio para logica de negocio y excepcion personalizada
import Servicio.UsuarioServicioImpl;
import Servicio.UsuarioServicio;
import excepciones.UsuarioException;

public class FormCrearUsuario extends JPanel {

    // Referencia a la ventana principal (JFrame) y al admin que esta logueado
    private JFrame ventana;
    private Usuario adminLogueado;

    // Servicio que maneja la logica de usuarios (crear, validar, etc.)
    private UsuarioServicio usuarioServicio = new UsuarioServicioImpl();

    // Constructor: recibe la ventana actual y el admin logueado
    public FormCrearUsuario(JFrame ventana, Usuario adminLogueado) {
        this.ventana = ventana;
        this.adminLogueado = adminLogueado;

        // Establece layout en grilla de 6 filas, 2 columnas
        setLayout(new GridLayout(6, 2));

        // Componentes de entrada
        JTextField campoNombre = new JTextField();// Campo de texto para nombre
        JPasswordField campoContrasena = new JPasswordField();// Campo de contraseña
        JComboBox<TipoUsuario> comboTipo = new JComboBox<>(TipoUsuario.values()); // Combo con tipos de usuario
        JButton botonCrear = new JButton("Crear"); // Boton para crear usuario
        JButton botonVolver = new JButton("Volver"); // Boton para volver al menu admin

        // Agrega los componentes al formulario
        add(new JLabel("Nombre:"));
        add(campoNombre);
        add(new JLabel("Contraseña:"));
        add(campoContrasena);
        add(new JLabel("Tipo:"));
        add(comboTipo);
        add(botonCrear);
        add(botonVolver);

        // Acción cuando se hace click en "Crear"
        botonCrear.addActionListener(e -> {
            try {
                // Crea un nuevo objeto Usuario con los datos ingresados
                Usuario nuevo = new Usuario();
                nuevo.setNombre(campoNombre.getText().trim());
                nuevo.setContrasena(new String(campoContrasena.getPassword()));
                nuevo.setTipo((TipoUsuario) comboTipo.getSelectedItem());

                // Intenta crearlo usando el servicio
                usuarioServicio.crear(nuevo);

                // Si todo sale bien, muestra mensaje de exito
                JOptionPane.showMessageDialog(this, "Usuario creado correctamente");

            } catch (UsuarioException ex) {
                // Si hay error de validacion o persistencia, muestra mensaje de error
                JOptionPane.showMessageDialog(this, "❌" + ex.getMessage());
            }
        });

        // Accion cuando se hace click en "Volver"
        botonVolver.addActionListener(e -> {
            // Vuelve al panel de administrador
            ventana.setContentPane(new PanelAdministrador(ventana, adminLogueado));
            ventana.revalidate(); // Refresca la ventana
        });
    }
}
