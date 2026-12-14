package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Acerca de: JDialog modal personalizado con autor, fecha y versión.
 *
 * @author Jesús López Franco
 */
public class DialogAcercaDe extends JDialog {

    public static final String VERSION = "1.0";

    public DialogAcercaDe(Frame padre) {
        super(padre, "Acerca de", true);   // true = modal
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel titulo = new JLabel("Club de Running", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        titulo.setForeground(new Color(0, 90, 160));

        JPanel datos = new JPanel(new GridLayout(5, 1, 4, 4));
        datos.add(centrado("Práctica 4 de Java: bases de datos"));
        datos.add(centrado("Autor: Jesús López Franco"));
        datos.add(centrado("2.º DAM · IES El Majuelo"));
        datos.add(centrado("Fecha: noviembre de 2026"));
        datos.add(centrado("Versión " + VERSION));

        JButton aceptar = new JButton("Aceptar");
        aceptar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botones.add(aceptar);

        JPanel contenido = new JPanel(new BorderLayout(10, 15));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 35, 15, 35));
        contenido.add(titulo, BorderLayout.NORTH);
        contenido.add(datos, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        setContentPane(contenido);

        getRootPane().setDefaultButton(aceptar);
        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    private static JLabel centrado(String texto) {
        return new JLabel(texto, SwingConstants.CENTER);
    }
}
