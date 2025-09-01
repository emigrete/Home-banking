package vista;

// Importa modelos, servicios y excepciones
import modelo.*;
import Servicio.*;
import excepciones.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;



public class PanelGestionUsuario extends JPanel {

    // Servicios para operar sobre usuarios, cuentas y tarjetas
    private UsuarioServicio usuarioServicio;
    private CuentaServicio cuentaServicio;
    private TarjetaServicio tarjetaServicio;


    // Usuario que se esta gestionando y el administrador logueado
    private Usuario usuario;
    private Usuario adminLogueado;

    // Ventana principal
    private JFrame ventana;

    public PanelGestionUsuario(JFrame ventana, Usuario adminLogueado, Usuario usuario) {
        this.ventana = ventana;
        this.usuario = usuario;
        this.adminLogueado = adminLogueado;

        // Inicializa los servicios
        this.usuarioServicio = new UsuarioServicioImpl();
        this.cuentaServicio = new CuentaServicioImpl();
        this.tarjetaServicio = new TarjetaServicioImpl();

        setLayout(new BorderLayout());

        // Titulo principal
        JLabel titulo = new JLabel("Administrando a: " + usuario.getNombre());
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        // Crea las pestañas
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.add("Cuentas", crearPanelCuentas());
        pestanas.add("Tarjetas", crearPanelTarjetas());
        pestanas.add("Usuario", crearPanelEdicionDeUsuario());
        pestanas.add("Movimientos de Tarjeta", new PanelMovimientosTarjeta(usuario));
        add(pestanas, BorderLayout.CENTER);

        // Boton para volver
        JButton botonVolver = new JButton("Volver");
        botonVolver.addActionListener(e -> {
            ventana.setContentPane(new SelectorUsuario(ventana, adminLogueado));
            ventana.revalidate();
        });
        add(botonVolver, BorderLayout.SOUTH);
    }

    // ======================
    // PANEL DE CUENTAS
    // ======================
    private JPanel crearPanelCuentas() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2));
        JTextField campoAlias = new JTextField();
        JComboBox<TipoCuenta> comboTipo = new JComboBox<>(TipoCuenta.values());
        JTextField campoSaldo = new JTextField();
        JTextField campoCbu = new JTextField();

        JButton botonAgregar = new JButton("Agregar");
        JButton botonEditar = new JButton("Editar");
        JButton botonEliminar = new JButton("Eliminar");

        form.setBorder(BorderFactory.createTitledBorder("Cuenta"));
        form.add(new JLabel("Alias:"));
        form.add(campoAlias);
        form.add(new JLabel("Tipo:"));
        form.add(comboTipo);
        form.add(new JLabel("Saldo:"));
        form.add(campoSaldo);
        form.add(new JLabel("CBU:"));
        form.add(campoCbu);
        form.add(botonAgregar);
        form.add(botonEditar);

        panel.add(form, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Alias", "Tipo", "Saldo", "CBU"}, 0);
        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel abajo = new JPanel();
        abajo.add(botonEliminar);
        panel.add(abajo, BorderLayout.SOUTH);

        actualizarTablaCuentas(modelo);

        // Al seleccionar una fila, completa los campos con los valores
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                campoAlias.setText(modelo.getValueAt(fila, 1).toString());
                comboTipo.setSelectedItem(modelo.getValueAt(fila, 2));
                campoSaldo.setText(modelo.getValueAt(fila, 3).toString());
                campoCbu.setText(modelo.getValueAt(fila, 4).toString());
            }
        });

        // Agregar cuenta
        botonAgregar.addActionListener(e -> {
            try {
                String alias = campoAlias.getText().trim();
                String saldoStr = campoSaldo.getText().trim();
                String cbu = campoCbu.getText().trim();

                if (alias.isEmpty() || saldoStr.isEmpty() || cbu.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Completa todos los campos");
                    return;
                }

                double saldo = Double.parseDouble(saldoStr);
                TipoCuenta tipo = (TipoCuenta) comboTipo.getSelectedItem();

                Cuenta cuenta = new Cuenta(0, alias, tipo, saldo, cbu, usuario);
                cuentaServicio.agregarCuenta(cuenta);
                JOptionPane.showMessageDialog(this, "Cuenta agregada");
                actualizarTablaCuentas(modelo);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌" + ex.getMessage());
            }
        });

        // Editar cuenta
        botonEditar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                try {
                    int id = (int) modelo.getValueAt(fila, 0);
                    String alias = campoAlias.getText().trim();
                    TipoCuenta tipo = (TipoCuenta) comboTipo.getSelectedItem();
                    double saldo = Double.parseDouble(campoSaldo.getText().trim());
                    String cbu = campoCbu.getText().trim();

                    Cuenta cuenta = new Cuenta(id, alias, tipo, saldo, cbu, usuario);
                    cuentaServicio.editarCuenta(cuenta);
                    JOptionPane.showMessageDialog(this, "Cuenta editada");
                    actualizarTablaCuentas(modelo);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona una fila para editar");
            }
        });

        // Eliminar cuenta
        botonEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                int id = (int) modelo.getValueAt(fila, 0);
                try {
                    cuentaServicio.eliminarCuenta(id);
                    JOptionPane.showMessageDialog(this, "Cuenta eliminada");
                    actualizarTablaCuentas(modelo);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "❌" + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona una fila");
            }
        });

        return panel;
    }

    private void actualizarTablaCuentas(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        try {
            List<Cuenta> cuentas = cuentaServicio.obtenerCuentasDeUsuario(usuario.getId());
            for (Cuenta c : cuentas) {
                modelo.addRow(new Object[]{c.getId(), c.getAlias(), c.getTipoCuenta(), c.getSaldo(), c.getCbu()});
            }
        } catch (CuentaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ======================
    // PANEL DE TARJETAS
    // ======================
    private JPanel crearPanelTarjetas() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(4, 2));
        JTextField campoNumero = new JTextField();
        JTextField campoDisponible = new JTextField();
        JTextField campoSaldo = new JTextField();

        JButton botonAgregar = new JButton("Agregar");
        JButton botonEditar = new JButton("Editar");
        JButton botonEliminar = new JButton("Eliminar");

        form.setBorder(BorderFactory.createTitledBorder("Tarjeta"));
        form.add(new JLabel("Numero:"));
        form.add(campoNumero);
        form.add(new JLabel("Disponible:"));
        form.add(campoDisponible);
        form.add(new JLabel("Saldo a pagar:"));
        form.add(campoSaldo);
        form.add(botonAgregar);
        form.add(botonEditar);

        panel.add(form, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Numero", "Disponible", "Saldo a pagar"}, 0);
        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel abajo = new JPanel();
        abajo.add(botonEliminar);
        panel.add(abajo, BorderLayout.SOUTH);

        actualizarTablaTarjetas(modelo);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                campoNumero.setText(modelo.getValueAt(fila, 1).toString());
                campoDisponible.setText(modelo.getValueAt(fila, 2).toString());
                campoSaldo.setText(modelo.getValueAt(fila, 3).toString());
            }
        });

        botonAgregar.addActionListener(e -> {
            try {
                String numero = campoNumero.getText().trim();
                double disponible = Double.parseDouble(campoDisponible.getText().trim());
                double saldo = Double.parseDouble(campoSaldo.getText().trim());

                Tarjeta tarjeta = new Tarjeta();
                tarjeta.setNumero(numero);
                tarjeta.setDisponible(disponible);
                tarjeta.setSaldoAPagar(saldo);
                tarjeta.setUsuario(usuario);

                tarjetaServicio.agregarTarjeta(tarjeta);
                JOptionPane.showMessageDialog(this, "Tarjeta agregada");
                actualizarTablaTarjetas(modelo);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage());
            }
        });

        botonEditar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                try {
                    int id = (int) modelo.getValueAt(fila, 0);
                    String numero = campoNumero.getText().trim();
                    double disponible = Double.parseDouble(campoDisponible.getText().trim());
                    double saldo = Double.parseDouble(campoSaldo.getText().trim());

                    Tarjeta tarjeta = new Tarjeta();
                    tarjeta.setId(id);
                    tarjeta.setNumero(numero);
                    tarjeta.setDisponible(disponible);
                    tarjeta.setSaldoAPagar(saldo);
                    tarjeta.setUsuario(usuario);

                    tarjetaServicio.editarTarjeta(tarjeta);
                    JOptionPane.showMessageDialog(this, "Tarjeta editada");
                    actualizarTablaTarjetas(modelo);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona una tarjeta");
            }
        });

        botonEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila != -1) {
                int id = (int) modelo.getValueAt(fila, 0);
                try {
                    tarjetaServicio.eliminarTarjeta(id);
                    JOptionPane.showMessageDialog(this, "Tarjeta eliminada");
                    actualizarTablaTarjetas(modelo);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona una tarjeta para eliminar");
            }
        });

        return panel;
    }

    private void actualizarTablaTarjetas(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        try {
            List<Tarjeta> tarjetas = tarjetaServicio.obtenerTarjetasDeUsuario(usuario.getId());
            for (Tarjeta t : tarjetas) {
                modelo.addRow(new Object[]{t.getId(), t.getNumero(), t.getDisponible(), t.getSaldoAPagar()});
            }
        } catch (TarjetaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ======================
    // PANEL DE USUARIO
    // ======================
    private JPanel crearPanelEdicionDeUsuario() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Editar/eliminar usuario"));

        JTextField campoNombreUsuario = new JTextField(usuario.getNombre());
        JPasswordField campoContrasenaUsuario = new JPasswordField(usuario.getContrasena());
        JComboBox<TipoUsuario> comboTipoUsuario = new JComboBox<>(TipoUsuario.values());
        comboTipoUsuario.setSelectedItem(usuario.getTipo());

        JButton btnGuardarUsuario = new JButton("Guardar cambios");
        JButton btnEliminarUsuario = new JButton("Eliminar usuario");

        panel.add(new JLabel("Nombre:"));
        panel.add(campoNombreUsuario);
        panel.add(new JLabel("Contrasena:"));
        panel.add(campoContrasenaUsuario);
        panel.add(new JLabel("Tipo:"));
        panel.add(comboTipoUsuario);
        panel.add(btnGuardarUsuario);
        panel.add(btnEliminarUsuario);

        // Guardar cambios
        btnGuardarUsuario.addActionListener(e -> {
            try {
                usuario.setNombre(campoNombreUsuario.getText().trim());
                usuario.setContrasena(new String(campoContrasenaUsuario.getPassword()));
                usuario.setTipo((TipoUsuario) comboTipoUsuario.getSelectedItem());

                usuarioServicio.editar(usuario);
                JOptionPane.showMessageDialog(this, "Usuario actualizado con exito");
            } catch (UsuarioException ex) {
                JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Eliminar usuario
        btnEliminarUsuario.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(this,
                    "Estas seguro de que queres eliminar este usuario?", "Confirmacion", JOptionPane.YES_NO_OPTION);
            if (confirmacion == JOptionPane.YES_OPTION) {
                try {
                    usuarioServicio.eliminar(usuario.getId());
                    JOptionPane.showMessageDialog(this, "Usuario eliminado");
                    ventana.setContentPane(new SelectorUsuario(ventana, adminLogueado));
                    ventana.revalidate();
                    ventana.repaint();
                } catch (UsuarioException ex) {
                    JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }



}
