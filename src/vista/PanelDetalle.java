package vista;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import controlador.CarreraDetalleDAO;
import controlador.DAOException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.Carrera;
import modelo.Corredor;

/**
 * Panel Visualizar > Detalle: muestra una a una las carreras del corredor
 * validado, moviéndose directamente sobre el ResultSet (CarreraDetalleDAO).
 * La fecha se cambia con un DatePicker y "Guardar" actualiza solo la carrera
 * visualizada. (Voluntario) Alta y baja de carreras.
 *
 * @author Jesús López Franco
 */
public class PanelDetalle extends JPanel {

    private CarreraDetalleDAO dao;      // se abre al entrar y se cierra al salir del panel
    private boolean modoAlta = false;   // true mientras se escribe una carrera nueva

    private final JLabel lblTitulo = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblPosicion = new JLabel(" ", SwingConstants.CENTER);
    private final JTextField txtNumero = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtDistancia = new JTextField();
    private final DatePicker dpFecha;
    private final JTextField txtTiempo = new JTextField();

    private final JButton btnPrimero = new JButton("|<");
    private final JButton btnAnterior = new JButton("<");
    private final JButton btnSiguiente = new JButton(">");
    private final JButton btnUltimo = new JButton(">|");
    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnNuevo = new JButton("Nueva");
    private final JButton btnBorrar = new JButton("Borrar");

    public PanelDetalle() {
        DatePickerSettings ajustes = new DatePickerSettings(Locale.of("es", "ES"));
        ajustes.setFormatForDatesCommonEra("dd/MM/yyyy");
        ajustes.setAllowEmptyDates(false);
        dpFecha = new DatePicker(ajustes);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));

        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 18f));
        JPanel norte = new JPanel(new GridLayout(2, 1));
        norte.add(lblTitulo);
        norte.add(lblPosicion);

        txtNumero.setEditable(false);   // la PK no se cambia
        JPanel datos = new JPanel(new GridLayout(5, 2, 10, 10));
        datos.add(new JLabel("Número:"));
        datos.add(txtNumero);
        datos.add(new JLabel("Carrera:"));
        datos.add(txtNombre);
        datos.add(new JLabel("Distancia (km):"));
        datos.add(txtDistancia);
        datos.add(new JLabel("Fecha:"));
        datos.add(dpFecha);
        datos.add(new JLabel("Tiempo (minutos):"));
        datos.add(txtTiempo);

        JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        for (JButton b : new JButton[]{btnPrimero, btnAnterior, btnSiguiente, btnUltimo}) {
            b.setPreferredSize(new Dimension(60, 28));
            navegacion.add(b);
        }
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 2));
        acciones.add(btnNuevo);
        acciones.add(btnBorrar);
        acciones.add(btnGuardar);

        JPanel sur = new JPanel(new GridLayout(2, 1, 5, 5));
        sur.add(navegacion);
        sur.add(acciones);

        btnPrimero.addActionListener(e -> mover(0));
        btnAnterior.addActionListener(e -> mover(1));
        btnSiguiente.addActionListener(e -> mover(2));
        btnUltimo.addActionListener(e -> mover(3));
        btnGuardar.addActionListener(e -> guardar());
        btnNuevo.addActionListener(e -> nuevaOCancelar());
        btnBorrar.addActionListener(e -> borrar());

        add(norte, BorderLayout.NORTH);
        // GridBagLayout centra el formulario sin estirar los campos
        JPanel centro = new JPanel(new GridBagLayout());
        txtNombre.setColumns(22);
        centro.add(datos);
        add(centro, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
    }

    /**
     * Abre el DAO con las carreras del corredor validado y muestra la primera.
     */
    public void abrir(Corredor corredor) throws DAOException {
        cerrar();
        lblTitulo.setText("Carreras de " + corredor.getNombre());
        dao = new CarreraDetalleDAO(corredor.getNumero());
        modoAlta = false;
        mostrar();
    }

    /** Cierra el DAO (ResultSet y Statement). Se llama al cambiar de panel o al salir. */
    public void cerrar() {
        if (dao != null) {
            try {
                dao.close();
            } catch (DAOException ex) {
                Mensajes.error(this, ex.getMessage());
            }
            dao = null;
        }
    }

    /** 0 = primero, 1 = anterior, 2 = siguiente, 3 = último. */
    private void mover(int accion) {
        try {
            switch (accion) {
                case 0 -> dao.primero();
                case 1 -> dao.anterior();
                case 2 -> dao.siguiente();
                default -> dao.ultimo();
            }
            mostrar();
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }

    /** Vuelca la carrera actual en el formulario y actualiza los botones. */
    private void mostrar() throws DAOException {
        Carrera c = dao.getActual();
        if (c == null) {
            lblPosicion.setText("Este corredor no tiene carreras. Pulsa \"Nueva\".");
            txtNumero.setText("");
            txtNombre.setText("");
            txtDistancia.setText("");
            dpFecha.setDate(LocalDate.now());
            txtTiempo.setText("");
        } else {
            lblPosicion.setText("Carrera " + dao.getPosicion() + " de " + dao.getTotal());
            txtNumero.setText(String.valueOf(c.getNumero()));
            txtNombre.setText(c.getNombre());
            txtDistancia.setText(String.valueOf(c.getDistancia()));
            dpFecha.setDate(c.getFecha());
            txtTiempo.setText(String.valueOf(c.getTiempo()));
        }
        actualizarBotones();
    }

    private void actualizarBotones() throws DAOException {
        boolean vacio = dao.estaVacio();
        boolean navegar = !modoAlta && !vacio;
        btnPrimero.setEnabled(navegar && !dao.esPrimero());
        btnAnterior.setEnabled(navegar && !dao.esPrimero());
        btnSiguiente.setEnabled(navegar && !dao.esUltimo());
        btnUltimo.setEnabled(navegar && !dao.esUltimo());
        btnBorrar.setEnabled(navegar);
        btnGuardar.setEnabled(modoAlta || !vacio);
        btnNuevo.setText(modoAlta ? "Cancelar" : "Nueva");
    }

    /**
     * Lee y comprueba el formulario.
     *
     * @return la carrera escrita, o null si hay algún error (ya avisado)
     */
    private Carrera leerFormulario() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            Mensajes.advertencia(this, "El nombre de la carrera no puede estar vacío.");
            return null;
        }
        float distancia;
        try {
            distancia = Float.parseFloat(txtDistancia.getText().trim().replace(',', '.'));
            if (distancia <= 0 || distancia > 1000) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Mensajes.advertencia(this, "La distancia debe ser un número de km mayor que 0 (p. ej. 21.1).");
            return null;
        }
        LocalDate fecha = dpFecha.getDate();
        if (fecha == null) {
            Mensajes.advertencia(this, "Elige una fecha válida.");
            return null;
        }
        if (fecha.isAfter(LocalDate.now())) {
            Mensajes.advertencia(this, "La fecha no puede ser posterior a hoy.");
            return null;
        }
        int tiempo;
        try {
            tiempo = Integer.parseInt(txtTiempo.getText().trim());
            if (tiempo <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Mensajes.advertencia(this, "El tiempo debe ser un número entero de minutos mayor que 0.");
            return null;
        }
        Carrera c = new Carrera();
        c.setNombre(nombre);
        c.setDistancia(distancia);
        c.setFecha(fecha);
        c.setTiempo(tiempo);
        return c;
    }

    /** Guarda la carrera visualizada (o inserta la nueva si estamos en modo alta). */
    private void guardar() {
        Carrera c = leerFormulario();
        if (c == null) {
            return;
        }
        try {
            if (modoAlta) {
                dao.insertar(c);
                modoAlta = false;
                Mensajes.informacion(this, "Carrera añadida.\nRecuerda pulsar \"Calcular\" en el Resumen "
                        + "para actualizar los km totales.");
            } else {
                dao.guardar(c);
                Mensajes.informacion(this, "Carrera guardada.");
            }
            mostrar();
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }

    /** Entra en modo alta (formulario vacío) o lo cancela. */
    private void nuevaOCancelar() {
        try {
            modoAlta = !modoAlta;
            if (modoAlta) {
                lblPosicion.setText("Nueva carrera: rellena los datos y pulsa Guardar");
                txtNumero.setText("(automático)");
                txtNombre.setText("");
                txtDistancia.setText("");
                dpFecha.setDate(LocalDate.now());
                txtTiempo.setText("");
                txtNombre.requestFocusInWindow();
                actualizarBotones();
            } else {
                mostrar();
            }
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }

    /** (Voluntario) Borra la carrera actual tras confirmarlo. */
    private void borrar() {
        if (!Mensajes.confirmar(this, "¿Borrar la carrera \"" + txtNombre.getText() + "\"?")) {
            return;
        }
        try {
            dao.borrar();
            mostrar();
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }
}
