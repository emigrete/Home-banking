package vista;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import modelo.Usuario;
import Servicio.UsuarioServicioImpl;
import Servicio.UsuarioServicio;
import excepciones.UsuarioException;

public class SelectorUsuario extends JPanel {

    // Ventana principal para poder cambiar el contenido segun la accion
    private JFrame ventana;

    // Usuario que esta logueado (debe ser admin)
    private Usuario adminLogueado;

    // Servicio que permite obtener usuarios
    private UsuarioServicio usuarioServicio = new UsuarioServicioImpl();

    // Constructor
    public SelectorUsuario(JFrame ventana, Usuario adminLogueado) {
        this.ventana = ventana;
        this.adminLogueado = adminLogueado;

        // Layout principal
        setLayout(new BorderLayout());

        // Etiqueta superior
        JLabel titulo = new JLabel("Seleccionar usuario para administrar:");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        add(titulo, BorderLayout.NORTH);

        // ComboBox donde se cargan los usuarios clientes
        JComboBox<Usuario> comboUsuarios = new JComboBox<>();

        try {
            // Se obtienen los usuarios de tipo CLIENTE desde el servicio
            List<Usuario> usuarios = usuarioServicio.obtenerUsuariosPorTipo(modelo.TipoUsuario.CLIENTE);
            for (Usuario u : usuarios) {
                comboUsuarios.addItem(u); // Se agregan al combo
            }
        } catch (UsuarioException e) {
            // Si hay error se muestra un mensaje
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }

        // Boton para seleccionar un usuario y administrarlo
        JButton botonSeleccionar = new JButton("Administrar usuario");
        botonSeleccionar.addActionListener(e -> {
            Usuario seleccionado = (Usuario) comboUsuarios.getSelectedItem();
            if (seleccionado != null) {
                // Carga el panel de gestion de usuario seleccionado
                ventana.setContentPane(new PanelGestionUsuario(ventana, adminLogueado, seleccionado));
                ventana.revalidate();
            }
        });

        // Boton para volver al panel de administrador
        JButton botonVolver = new JButton("Volver");
        botonVolver.addActionListener(e -> {
            ventana.setContentPane(new PanelAdministrador(ventana, adminLogueado));
            ventana.revalidate();
        });

        // Panel central con el combo y el boton
        JPanel centro = new JPanel(new GridLayout(2, 1));
        centro.add(comboUsuarios);      // Combo con usuarios
        centro.add(botonSeleccionar);   // Boton para administrarlos
        add(centro, BorderLayout.CENTER);

        // Boton volver abajo de todo
        add(botonVolver, BorderLayout.SOUTH);
    }
}
