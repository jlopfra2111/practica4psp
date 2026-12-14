package vista;

import controlador.ConexionBD;
import controlador.DAOException;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import modelo.Corredor;

/**
 * Ventana principal (JFrame) con varios JPanel.
 * Menú: Validar (Entrar / Salir), Visualizar (Detalle / Resumen) y Acerca de.
 * Las opciones se activan o desactivan según haya o no un corredor validado.
 *
 * @author Jesús López Franco
 */
public class Principal extends JFrame {

    private final PanelInicio panelInicio = new PanelInicio();
    private final PanelEntrar panelEntrar;
    private final PanelDetalle panelDetalle = new PanelDetalle();
    private final PanelResumen panelResumen = new PanelResumen();

    private final JMenuItem itemEntrar = new JMenuItem("Entrar");
    private final JMenuItem itemSalir = new JMenuItem("Salir");
    private final JMenu menuVisualizar = new JMenu("Visualizar");
    private final JMenuItem itemDetalle = new JMenuItem("Detalle");
    private final JMenuItem itemResumen = new JMenuItem("Resumen");
    private final JMenuItem itemAcercaDe = new JMenuItem("Autor y versión");

    /** Corredor validado (null si no hay sesión). */
    private Corredor corredor;

    public Principal() {
        super("Club de Running · Práctica 4 BDs (PostgreSQL)");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salirAplicacion();
            }
        });

        panelEntrar = new PanelEntrar(this::sesionIniciada, () -> cambiarPanel(panelInicio));

        setJMenuBar(crearMenu());
        cambiarPanel(panelInicio);
        actualizarMenu();

        setSize(new Dimension(720, 520));
        setMinimumSize(new Dimension(640, 460));
        setLocationRelativeTo(null);
    }

    private JMenuBar crearMenu() {
        JMenu menuValidar = new JMenu("Validar");
        menuValidar.setMnemonic(KeyEvent.VK_V);
        menuValidar.add(itemEntrar);
        menuValidar.add(itemSalir);

        menuVisualizar.setMnemonic(KeyEvent.VK_I);
        menuVisualizar.add(itemDetalle);
        menuVisualizar.add(itemResumen);

        JMenu menuAcercaDe = new JMenu("Acerca de");
        menuAcercaDe.setMnemonic(KeyEvent.VK_A);
        menuAcercaDe.add(itemAcercaDe);

        itemEntrar.addActionListener(e -> {
            cambiarPanel(panelEntrar);
            panelEntrar.enfocar();
        });
        itemSalir.addActionListener(e -> cerrarSesion());
        itemDetalle.addActionListener(e -> verDetalle());
        itemResumen.addActionListener(e -> verResumen());
        itemAcercaDe.addActionListener(e -> new DialogAcercaDe(this).setVisible(true));

        JMenuBar barra = new JMenuBar();
        barra.add(menuValidar);
        barra.add(menuVisualizar);
        barra.add(menuAcercaDe);
        return barra;
    }

    /** Activa/desactiva las opciones del menú según el estado de la sesión. */
    private void actualizarMenu() {
        boolean conSesion = corredor != null;
        itemEntrar.setEnabled(!conSesion);
        itemSalir.setEnabled(conSesion);
        menuVisualizar.setEnabled(conSesion);
        itemDetalle.setEnabled(conSesion);
        itemResumen.setEnabled(conSesion);
    }

    /** Lo llama PanelEntrar cuando el usuario y la contraseña son correctos. */
    private void sesionIniciada(Corredor c) {
        corredor = c;
        actualizarMenu();
        setTitle("Club de Running · " + c.getNombre());
        verResumen();
    }

    private void verDetalle() {
        try {
            panelDetalle.abrir(corredor);   // abre el ResultSet actualizable
            cambiarPanel(panelDetalle);
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }

    private void verResumen() {
        try {
            panelResumen.cargar(corredor.getNumero());
            cambiarPanel(panelResumen);
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }

    /** Cierra la sesión: vuelve al inicio y desactiva el menú. */
    private void cerrarSesion() {
        corredor = null;
        cambiarPanel(panelInicio);
        actualizarMenu();
        setTitle("Club de Running · Práctica 4 BDs (PostgreSQL)");
    }

    /**
     * Cambia el panel visible. Si se sale del Detalle, se cierra su DAO
     * (ResultSet y Statement).
     */
    private void cambiarPanel(JPanel panel) {
        if (getContentPane() == panelDetalle && panel != panelDetalle) {
            panelDetalle.cerrar();
        }
        setContentPane(panel);
        revalidate();
        repaint();
    }

    private void salirAplicacion() {
        if (Mensajes.confirmar(this, "¿Salir de la aplicación?")) {
            panelDetalle.cerrar();
            ConexionBD.cerrar();
            dispose();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignorada) {
            // si no está Nimbus se usa el aspecto por defecto
        }
        SwingUtilities.invokeLater(() -> new Principal().setVisible(true));
    }
}
