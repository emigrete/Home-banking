package vista;

import javax.swing.*;
import java.awt.*;
import modelo.Usuario;

public class PanelAdministrador extends JPanel {

    // Ventana principal del sistema (JFrame) y el usuario administrador logueado
    private JFrame ventana;
    private Usuario adminLogueado;

    // Constructor: recibe la ventana y el admin activo
    public PanelAdministrador(JFrame ventana, Usuario adminLogueado) {
        this.ventana = ventana;
        this.adminLogueado = adminLogueado;

        // Usa BorderLayout para distribuir elementos en norte, centro y sur
        setLayout(new BorderLayout());

        // Titulo en la parte superior
        JLabel titulo = new JLabel("Panel Administrador");
        titulo.setFont(new Font("Arial", Font.BOLD, 20)); // Fuente personalizada
        titulo.setHorizontalAlignment(SwingConstants.CENTER); // Centrado horizontal
        add(titulo, BorderLayout.NORTH);

        // Panel con botones en el centro (grid de 1 fila, 2 columnas, con espacio de 20px)
        JPanel botones = new JPanel(new GridLayout(1, 2, 20, 20));
        JButton botonCrear = new JButton("Crear usuario");
        JButton botonAdministrar = new JButton("Administrar usuarios");

        // Accion para boton "Crear usuario": cambia a FormCrearUsuario
        botonCrear.addActionListener(e -> {
            ventana.setContentPane(new FormCrearUsuario(ventana, adminLogueado));
            ventana.revalidate(); // Refresca el contenido de la ventana
        });

        // Accion para boton "Administrar usuarios": cambia a SelectorUsuario
        botonAdministrar.addActionListener(e -> {
            ventana.setContentPane(new SelectorUsuario(ventana, adminLogueado));
            ventana.revalidate();
        });

        // Agrega los botones al panel central
        botones.add(botonCrear);
        botones.add(botonAdministrar);
        add(botones, BorderLayout.CENTER);

        // Boton en la parte inferior para cerrar sesion y volver al login
        JButton botonLogout = new JButton("Cerrar sesion");
        botonLogout.addActionListener(e -> {
            ventana.setContentPane(new LoginPanel(ventana));
            ventana.revalidate();
        });

        add(botonLogout, BorderLayout.SOUTH);
    }
}
