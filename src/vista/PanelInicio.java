package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Panel de bienvenida. Se muestra al arrancar y al cerrar la sesión.
 *
 * @author Jesús López Franco
 */
public class PanelInicio extends JPanel {

    public PanelInicio() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titulo = new JLabel("Club de Running", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 34f));
        titulo.setForeground(new Color(0, 90, 160));

        JLabel subtitulo = new JLabel("Corredores y carreras · Validar > Entrar para empezar",
                SwingConstants.CENTER);
        subtitulo.setFont(subtitulo.getFont().deriveFont(14f));

        add(titulo, BorderLayout.CENTER);
        add(subtitulo, BorderLayout.SOUTH);
    }
}
