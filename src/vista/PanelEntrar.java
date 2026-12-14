package vista;

import controlador.CorredorDAO;
import controlador.DAOException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.Corredor;

/**
 * Panel Validar > Entrar: pide usuario y contraseña y los comprueba en la BD
 * con CorredorDAO (PreparedStatement). Si son correctos avisa a la ventana
 * principal para que active el resto del menú.
 *
 * @author Jesús López Franco
 */
public class PanelEntrar extends JPanel {

    private final JTextField txtUsuario = new JTextField(15);
    private final JPasswordField txtContrasena = new JPasswordField(15);
    private final JButton btnAceptar = new JButton("Entrar");
    private final JButton btnCancelar = new JButton("Cancelar");

    private final CorredorDAO corredorDAO = new CorredorDAO();
    private final Consumer<Corredor> alValidar;
    private final Runnable alCancelar;

    /**
     * @param alValidar qué hacer con el corredor validado
     * @param alCancelar qué hacer si se cancela
     */
    public PanelEntrar(Consumer<Corredor> alValidar, Runnable alCancelar) {
        this.alValidar = alValidar;
        this.alCancelar = alCancelar;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 15));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 60, 40));

        JLabel titulo = new JLabel("Validación", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));

        JPanel datos = new JPanel(new GridLayout(2, 2, 10, 12));
        datos.add(new JLabel("Usuario:"));
        datos.add(txtUsuario);
        datos.add(new JLabel("Contraseña:"));
        datos.add(txtContrasena);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        botones.add(btnCancelar);
        botones.add(btnAceptar);

        btnAceptar.addActionListener(e -> entrar());
        txtContrasena.addActionListener(e -> entrar());   // Enter en la contraseña
        btnCancelar.addActionListener(e -> {
            limpiar();
            alCancelar.run();
        });

        add(titulo, BorderLayout.NORTH);
        // GridBagLayout centra el formulario sin estirar los campos
        JPanel centro = new JPanel(new GridBagLayout());
        centro.add(datos);
        add(centro, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    private void entrar() {
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        if (usuario.isEmpty() || contrasena.isEmpty()) {
            Mensajes.advertencia(this, "Escribe el usuario y la contraseña.");
            return;
        }
        try {
            Corredor c = corredorDAO.validar(usuario, contrasena);
            if (c == null) {
                Mensajes.advertencia(this, "Usuario o contraseña incorrectos.");
                txtContrasena.setText("");
                txtContrasena.requestFocusInWindow();
            } else {
                limpiar();
                alValidar.accept(c);
            }
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }

    /** Deja el formulario vacío. */
    public void limpiar() {
        txtUsuario.setText("");
        txtContrasena.setText("");
    }

    /** Pone el foco en el usuario al mostrar el panel. */
    public void enfocar() {
        txtUsuario.requestFocusInWindow();
    }
}
