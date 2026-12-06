// Ventana de administración para crear, consultar, actualizar y eliminar novedades institucionales.
package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import excepciones.ValidacionException;
import modelo.Administrador;
import modelo.Novedad;
import persistencia.GestorAuditoria;
import persistencia.GestorNovedades;
import util.Validador;

// Aquí se aplica herencia: la ventana es un JFrame y reutiliza todo su comportamiento
public class VentanaAdminNovedades extends JFrame implements ActionListener {

    private static final String[] COLUMNAS = {"Código", "Nombre", "Fecha", "Lugar", "DUTS", "Descripción"};

    private Administrador administrador;
    private GestorNovedades gestorNovedades;

    private JTextField txtNombre;
    private JTextField txtFecha;
    private JTextField txtLugar;
    private JTextField txtValorDuts;
    private JTextArea txtDescripcion;
    private JTextArea txtCondiciones;
    private JButton btnCrear;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnCerrar;
    private DefaultTableModel modeloTabla;
    private JTable tablaNovedades;
    private String codigoEnEdicion;

    public VentanaAdminNovedades(Administrador administrador, GestorNovedades gestorNovedades) {
        super("DUTS Wallet - Administración de novedades");
        this.administrador = administrador;
        this.gestorNovedades = gestorNovedades;
        setSize(900, 580);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        crearPanelFormulario();
        crearTabla();
        crearBotones();
        cargarTabla();
    }

    // Panel superior con los campos del formulario
    private void crearPanelFormulario() {
        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(null);
        // BorderLayout.NORTH usa el tamaño preferido para reservar espacio al formulario
        panelFormulario.setPreferredSize(new Dimension(900, 190));

        txtNombre = new JTextField(25);
        agregarCampoTexto(panelFormulario, "Nombre:", 16, txtNombre);
        txtFecha = new JTextField(15);
        agregarCampoTexto(panelFormulario, "Fecha (yyyy-MM-dd):", 54, txtFecha);
        txtLugar = new JTextField(25);
        agregarCampoTexto(panelFormulario, "Lugar:", 92, txtLugar);
        txtValorDuts = new JTextField(8);
        agregarCampoTexto(panelFormulario, "Valor DUTS:", 130, txtValorDuts);

        JLabel lblDescripcion = new JLabel("Descripción:");
        lblDescripcion.setBounds(445, 16, 120, 20);
        panelFormulario.add(lblDescripcion);
        txtDescripcion = new JTextArea(3, 35);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        JScrollPane scrollDescripcion = new JScrollPane(txtDescripcion);
        scrollDescripcion.setBounds(445, 38, 420, 55);
        panelFormulario.add(scrollDescripcion);

        JLabel lblCondiciones = new JLabel("Condiciones:");
        lblCondiciones.setBounds(445, 100, 120, 20);
        panelFormulario.add(lblCondiciones);
        txtCondiciones = new JTextArea(3, 35);
        txtCondiciones.setLineWrap(true);
        txtCondiciones.setWrapStyleWord(true);
        JScrollPane scrollCondiciones = new JScrollPane(txtCondiciones);
        scrollCondiciones.setBounds(445, 122, 420, 55);
        panelFormulario.add(scrollCondiciones);

        add(panelFormulario, BorderLayout.NORTH);
    }

    // Auxiliar para agregar campos de texto al formulario
    private void agregarCampoTexto(JPanel panel, String etiqueta, int y, JTextField campo) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setBounds(15, y, 135, 24);
        panel.add(lbl);
        campo.setBounds(155, y, 270, 24);
        panel.add(campo);
    }

    // Tabla central con todas las novedades
    private void crearTabla() {
        modeloTabla = new DefaultTableModel(COLUMNAS, 0);
        tablaNovedades = new JTable(modeloTabla);
        // Se quita el editor para que las celdas no se puedan modificar
        tablaNovedades.setDefaultEditor(Object.class, null);
        add(new JScrollPane(tablaNovedades), BorderLayout.CENTER);
    }

    // Panel inferior con los botones del CRUD
    private void crearBotones() {
        JPanel panelBotones = new JPanel(new FlowLayout());
        btnCrear = new JButton("Crear novedad");
        btnCrear.addActionListener(this);
        panelBotones.add(btnCrear);
        btnActualizar = new JButton("Actualizar novedad");
        btnActualizar.addActionListener(this);
        panelBotones.add(btnActualizar);
        btnEliminar = new JButton("Eliminar novedad");
        btnEliminar.addActionListener(this);
        panelBotones.add(btnEliminar);
        btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(this);
        panelBotones.add(btnCerrar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    // Llena la tabla con todas las novedades
    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        ArrayList<Novedad> novedades = gestorNovedades.listar();
        for (int i = 0; i < novedades.size(); i++) {
            Novedad novedad = novedades.get(i);
            Object[] fila = {novedad.getCodigo(), novedad.getNombre(), novedad.getFecha().toString(),
                novedad.getLugar(), novedad.getValorDuts(), novedad.getDescripcion()};
            modeloTabla.addRow(fila);
        }
    }

    // Devuelve la novedad seleccionada, o null si no hay ninguna
    private Novedad obtenerNovedadSeleccionada() {
        int fila = tablaNovedades.getSelectedRow();
        if (fila == -1) {
            return null;
        }
        String codigo = (String) modeloTabla.getValueAt(fila, 0);
        return gestorNovedades.buscarPorCodigo(codigo);
    }

    // Valida y lee valorDuts: puede ser 0 o mayor (no negativo)
    private int leerValorDuts() throws ValidacionException {
        Validador.validarNoVacio(txtValorDuts.getText(), "Valor DUTS");
        int valor;
        try {
            valor = Integer.parseInt(txtValorDuts.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo Valor DUTS debe ser un número entero");
        }
        if (valor < 0) {
            throw new ValidacionException("El valor en DUTS no puede ser negativo");
        }
        return valor;
    }

    // Crea una novedad con validaciones
    private void crearNovedad() throws ValidacionException {
        String nombre = txtNombre.getText().trim();
        Validador.validarNoVacio(nombre, "Nombre");
        Validador.validarSinPuntoYComa(nombre, "Nombre");
        LocalDate fecha = Validador.validarFecha(txtFecha.getText(), "Fecha");
        String lugar = txtLugar.getText().trim();
        Validador.validarNoVacio(lugar, "Lugar");
        Validador.validarSinPuntoYComa(lugar, "Lugar");
        int valorDuts = leerValorDuts();
        String descripcion = txtDescripcion.getText().trim();
        Validador.validarNoVacio(descripcion, "Descripción");
        Validador.validarSinPuntoYComa(descripcion, "Descripción");
        String condiciones = txtCondiciones.getText().trim();
        Validador.validarNoVacio(condiciones, "Condiciones");
        Validador.validarSinPuntoYComa(condiciones, "Condiciones");

        gestorNovedades.crear(nombre, descripcion, fecha, lugar, valorDuts, condiciones);
        GestorAuditoria.registrar(administrador.getNombreUsuario(), "CREAR_NOVEDAD", nombre);
        limpiarCampos();
        cargarTabla();
    }

    // Carga la novedad seleccionada en el formulario para modificar solo los campos necesarios
    private void iniciarEdicion() throws ValidacionException {
        Novedad novedad = obtenerNovedadSeleccionada();
        if (novedad == null) {
            throw new ValidacionException("Seleccione una novedad de la tabla");
        }
        txtNombre.setText(novedad.getNombre());
        txtFecha.setText(novedad.getFecha().toString());
        txtLugar.setText(novedad.getLugar());
        txtValorDuts.setText(String.valueOf(novedad.getValorDuts()));
        txtDescripcion.setText(novedad.getDescripcion());
        txtCondiciones.setText(novedad.getCondiciones());
        codigoEnEdicion = novedad.getCodigo();
        btnActualizar.setText("Guardar cambios");
        txtNombre.requestFocus();
    }

    // Guarda los cambios de la novedad que se está editando
    private void guardarActualizacion() throws ValidacionException {
        String nombre = txtNombre.getText().trim();
        Validador.validarNoVacio(nombre, "Nombre");
        Validador.validarSinPuntoYComa(nombre, "Nombre");
        LocalDate fecha = Validador.validarFecha(txtFecha.getText(), "Fecha");
        String lugar = txtLugar.getText().trim();
        Validador.validarNoVacio(lugar, "Lugar");
        Validador.validarSinPuntoYComa(lugar, "Lugar");
        int valorDuts = leerValorDuts();
        String descripcion = txtDescripcion.getText().trim();
        Validador.validarNoVacio(descripcion, "Descripción");
        Validador.validarSinPuntoYComa(descripcion, "Descripción");
        String condiciones = txtCondiciones.getText().trim();
        Validador.validarNoVacio(condiciones, "Condiciones");
        Validador.validarSinPuntoYComa(condiciones, "Condiciones");

        gestorNovedades.actualizar(codigoEnEdicion, nombre, descripcion, fecha, lugar, valorDuts, condiciones);
        GestorAuditoria.registrar(administrador.getNombreUsuario(), "ACTUALIZAR_NOVEDAD", codigoEnEdicion);
        limpiarCampos();
        cargarTabla();
    }

    // Elimina la novedad seleccionada
    private void eliminarNovedad() throws ValidacionException {
        Novedad novedad = obtenerNovedadSeleccionada();
        if (novedad == null) {
            throw new ValidacionException("Seleccione una novedad de la tabla");
        }
        gestorNovedades.eliminar(novedad.getCodigo());
        GestorAuditoria.registrar(administrador.getNombreUsuario(), "ELIMINAR_NOVEDAD", novedad.getCodigo());
        limpiarCampos();
        cargarTabla();
    }

    // Limpia los campos del formulario y sale del modo edición si estaba activo
    private void limpiarCampos() {
        txtNombre.setText("");
        txtFecha.setText("");
        txtLugar.setText("");
        txtValorDuts.setText("");
        txtDescripcion.setText("");
        txtCondiciones.setText("");
        codigoEnEdicion = null;
        btnActualizar.setText("Actualizar novedad");
    }

    // Único método que atiende los eventos de la ventana
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnCrear) {
                crearNovedad();
                JOptionPane.showMessageDialog(this, "Novedad creada");
            } else if (e.getSource() == btnActualizar) {
                if (codigoEnEdicion == null) {
                    iniciarEdicion();
                } else {
                    guardarActualizacion();
                    JOptionPane.showMessageDialog(this, "Novedad actualizada");
                }
            } else if (e.getSource() == btnEliminar) {
                eliminarNovedad();
                JOptionPane.showMessageDialog(this, "Novedad eliminada");
            } else if (e.getSource() == btnCerrar) {
                dispose();
            }
        } catch (ValidacionException error) {
            GestorAuditoria.registrar(administrador.getNombreUsuario(), "ERROR", "Admin Novedades: " + error.getMessage());
            JOptionPane.showMessageDialog(this, error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
