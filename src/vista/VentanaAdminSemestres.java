// Ventana para que el administrador actualice el semestre de un estudiante.
package vista;

import excepciones.ValidacionException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import modelo.Estudiante;
import modelo.Usuario;
import persistencia.GestorAuditoria;
import persistencia.GestorNotificaciones;
import persistencia.GestorUsuarios;
import util.Validador;

// Aquí se aplica herencia: la ventana es un JFrame y reutiliza todo su comportamiento
public class VentanaAdminSemestres extends JFrame implements ActionListener {

    private Usuario admin;
    private GestorUsuarios gestorUsuarios;
    private GestorNotificaciones gestorNotificaciones;

    private JComboBox<String> cmbEstudiantes;
    private JLabel lblSemestreActual;
    private JComboBox<String> cmbSemestre;
    private JButton btnActualizar;
    private JButton btnCancelar;

    public VentanaAdminSemestres(Usuario admin, GestorUsuarios gestorUsuarios, GestorNotificaciones gestorNotificaciones) {
        super("DUTS Wallet - Gestionar semestres");
        this.admin = admin;
        this.gestorUsuarios = gestorUsuarios;
        this.gestorNotificaciones = gestorNotificaciones;
        setSize(500, 300);
        setLayout(null);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        crearCampos();
        crearBotones();
        actualizarSemestreActual();
    }

    private void crearCampos() {
        JLabel lblEstudiante = new JLabel("Selecciona un estudiante:");
        lblEstudiante.setBounds(30, 30, 200, 25);
        add(lblEstudiante);

        cmbEstudiantes = crearComboBoxEstudiantes();
        cmbEstudiantes.setBounds(240, 30, 230, 25);
        // Al cambiar el estudiante se actualiza la etiqueta del semestre actual
        cmbEstudiantes.addActionListener(this);
        add(cmbEstudiantes);

        JLabel lblTituloActual = new JLabel("Semestre actual:");
        lblTituloActual.setBounds(30, 80, 200, 25);
        add(lblTituloActual);

        // Este label se actualiza dinámicamente al cambiar el estudiante seleccionado
        lblSemestreActual = new JLabel("-");
        lblSemestreActual.setBounds(240, 80, 230, 25);
        add(lblSemestreActual);

        JLabel lblSemestre = new JLabel("Nuevo semestre:");
        lblSemestre.setBounds(30, 130, 200, 25);
        add(lblSemestre);

        cmbSemestre = crearComboBoxSemestre();
        cmbSemestre.setBounds(240, 130, 230, 25);
        add(cmbSemestre);
    }

    private JComboBox<String> crearComboBoxEstudiantes() {
        ArrayList<String> opciones = new ArrayList<String>();
        ArrayList<Estudiante> estudiantes = gestorUsuarios.listarEstudiantes();
        for (int i = 0; i < estudiantes.size(); i++) {
            Estudiante e = estudiantes.get(i);
            opciones.add(e.getNombreCompleto() + " - " + e.getDocumento());
        }
        JComboBox<String> combo = new JComboBox<String>(opciones.toArray(new String[0]));
        return combo;
    }

    private JComboBox<String> crearComboBoxSemestre() {
        String[] opciones = new String[10];
        for (int i = 1; i <= 10; i++) {
            String nivel = (i >= 1 && i <= 6) ? "Tecnología" : "Ingeniería";
            opciones[i - 1] = i + " - " + nivel;
        }
        JComboBox<String> combo = new JComboBox<String>(opciones);
        combo.setSelectedIndex(0);
        return combo;
    }

    private void crearBotones() {
        btnActualizar = new JButton("Actualizar");
        btnActualizar.setBounds(100, 200, 120, 30);
        btnActualizar.addActionListener(this);
        add(btnActualizar);

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(260, 200, 120, 30);
        btnCancelar.addActionListener(this);
        add(btnCancelar);
    }

    // Refresca la etiqueta con el semestre y nivel del estudiante actualmente seleccionado
    private void actualizarSemestreActual() {
        if (cmbEstudiantes.getItemCount() == 0) {
            lblSemestreActual.setText("-");
            return;
        }
        String seleccion = (String) cmbEstudiantes.getSelectedItem();
        String[] partes = seleccion.split(" - ");
        String documento = partes[partes.length - 1];
        Estudiante estudiante = gestorUsuarios.buscarEstudiantePorDocumento(documento);
        if (estudiante != null) {
            lblSemestreActual.setText(estudiante.getSemestre() + "  (" + estudiante.getNivelCarrera() + ")");
        }
    }

    private void actualizar() throws ValidacionException {
        if (cmbEstudiantes.getItemCount() == 0) {
            throw new ValidacionException("No hay estudiantes registrados");
        }

        String seleccion = (String) cmbEstudiantes.getSelectedItem();
        String[] partes = seleccion.split(" - ");
        String documento = partes[partes.length - 1];

        // El combo de semestre ahora devuelve "1 - Tecnología", extraemos solo el número
        String semestreSeleccionado = (String) cmbSemestre.getSelectedItem();
        int nuevoSemestre = Integer.parseInt(semestreSeleccionado.split(" - ")[0]);
        Validador.validarSemestre(nuevoSemestre);

        // Se actualiza el semestre
        gestorUsuarios.actualizarSemestre(documento, nuevoSemestre);

        // Se registra en auditoría
        GestorAuditoria.registrar(admin.getNombreUsuario(), "ACTUALIZAR_SEMESTRE",
                documento + " a semestre " + nuevoSemestre);

        // Se notifica al estudiante
        String mensaje = "Tu semestre fue actualizado a " + nuevoSemestre + ". Nuevo nivel: "
                + obtenerNivelCarrera(nuevoSemestre);
        gestorNotificaciones.agregar(documento, mensaje);
    }

    private String obtenerNivelCarrera(int semestre) {
        if (semestre >= 1 && semestre <= 6) {
            return "Tecnología";
        }
        return "Ingeniería";
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Al cambiar el estudiante seleccionado se refresca el semestre actual
        if (e.getSource() == cmbEstudiantes) {
            actualizarSemestreActual();
            return;
        }
        try {
            if (e.getSource() == btnActualizar) {
                actualizar();
                JOptionPane.showMessageDialog(this, "Semestre actualizado exitosamente");
                dispose();
            } else if (e.getSource() == btnCancelar) {
                dispose();
            }
        } catch (ValidacionException error) {
            GestorAuditoria.registrar(admin.getNombreUsuario(), "ERROR",
                    "Gestionar semestres: " + error.getMessage());
            JOptionPane.showMessageDialog(this, error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
