package vista;

import controlador.CarreraDAO;
import controlador.CorredorDAO;
import controlador.DAOException;
import controlador.ExportadorCSV;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import modelo.Carrera;
import modelo.Corredor;

/**
 * Panel Visualizar > Resumen: todos los datos del corredor (tabla A) con
 * su foto y el campo calculado, y un JTable con todas sus carreras (tabla B).
 * El botón "Calcular" recalcula los km totales y los guarda en la BD.
 * (Voluntario) Filtro por nombre de carrera y exportación a CSV.
 *
 * @author Jesús López Franco
 */
public class PanelResumen extends JPanel {

    /** Carpeta donde están las fotos (la BD guarda solo el nombre del fichero). */
    private static final String CARPETA_FOTOS = "fotos";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CorredorDAO corredorDAO = new CorredorDAO();
    private final CarreraDAO carreraDAO = new CarreraDAO();

    private Corredor corredor;
    private Collection<Carrera> carreras = new ArrayList<>();

    private final JLabel lblFoto = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblNumero = new JLabel();
    private final JLabel lblUsuario = new JLabel();
    private final JLabel lblNombre = new JLabel();
    private final JLabel lblKm = new JLabel();
    private final JButton btnCalcular = new JButton("Calcular");
    private final JButton btnExportar = new JButton("Exportar CSV");
    private final JTextField txtFiltro = new JTextField(18);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Nº", "Carrera", "Distancia (km)", "Fecha", "Tiempo (min)"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;   // el resumen es de solo lectura
        }

        @Override
        public Class<?> getColumnClass(int columna) {
            return switch (columna) {
                case 0, 4 -> Integer.class;
                case 2 -> Float.class;
                default -> String.class;
            };
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final TableRowSorter<DefaultTableModel> ordenador = new TableRowSorter<>(modelo);

    public PanelResumen() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        // ---- Datos del corredor (tabla A) ----
        lblFoto.setPreferredSize(new java.awt.Dimension(130, 130));
        lblFoto.setBorder(BorderFactory.createEtchedBorder());

        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 18f));
        lblKm.setFont(lblKm.getFont().deriveFont(Font.BOLD, 15f));
        JPanel datos = new JPanel(new GridLayout(4, 1, 4, 4));
        datos.add(lblNombre);
        datos.add(lblNumero);
        datos.add(lblUsuario);
        datos.add(lblKm);

        JPanel botonesCorredor = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botonesCorredor.add(btnCalcular);
        JPanel centroCorredor = new JPanel(new BorderLayout(5, 5));
        centroCorredor.add(datos, BorderLayout.CENTER);
        centroCorredor.add(botonesCorredor, BorderLayout.SOUTH);

        JPanel corredorPanel = new JPanel(new BorderLayout(15, 0));
        corredorPanel.add(lblFoto, BorderLayout.WEST);
        corredorPanel.add(centroCorredor, BorderLayout.CENTER);

        // ---- Carreras (tabla B) ----
        tabla.setRowSorter(ordenador);
        tabla.setFillsViewportHeight(true);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(35);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(240);

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filtro.add(new JLabel("Buscar carrera:"));
        filtro.add(txtFiltro);
        filtro.add(btnExportar);

        JPanel carrerasPanel = new JPanel(new BorderLayout(5, 5));
        carrerasPanel.add(filtro, BorderLayout.NORTH);
        carrerasPanel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnCalcular.addActionListener(e -> calcular());
        btnExportar.addActionListener(e -> exportar());
        txtFiltro.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });

        add(corredorPanel, BorderLayout.NORTH);
        add(carrerasPanel, BorderLayout.CENTER);
    }

    /** Lee de la BD el corredor y sus carreras y los muestra. */
    public void cargar(int corNumero) throws DAOException {
        corredor = corredorDAO.leer(corNumero);
        carreras = carreraDAO.listarPorCorredor(corNumero);

        lblNombre.setText(corredor.getNombre());
        lblNumero.setText("Nº de corredor: " + corredor.getNumero());
        lblUsuario.setText("Usuario: " + corredor.getUsuario());
        mostrarKm();
        lblFoto.setIcon(cargarFoto(corredor.getFoto()));

        modelo.setRowCount(0);
        for (Carrera c : carreras) {
            modelo.addRow(new Object[]{c.getNumero(), c.getNombre(), c.getDistancia(),
                c.getFecha().format(FECHA), c.getTiempo()});
        }
        txtFiltro.setText("");
    }

    private void mostrarKm() {
        lblKm.setText(String.format("Km totales: %.2f km (%d carreras)",
                corredor.getKmTotales(), carreras.size()));
    }

    /** Carga la foto de la carpeta fotos/ (o default.jpg) y la escala a 120x120. */
    private ImageIcon cargarFoto(String fichero) {
        File f = new File(CARPETA_FOTOS, fichero == null ? "default.jpg" : fichero);
        if (!f.exists()) {
            f = new File(CARPETA_FOTOS, "default.jpg");
        }
        if (!f.exists()) {
            return null;
        }
        Image img = new ImageIcon(f.getPath()).getImage()
                .getScaledInstance(120, 120, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /** Recalcula el campo calculado, lo guarda en la BD y lo muestra. */
    private void calcular() {
        try {
            float anterior = corredor.getKmTotales();
            float total = corredorDAO.calcularKmTotales(corredor.getNumero());
            corredor.setKmTotales(total);
            carreras = carreraDAO.listarPorCorredor(corredor.getNumero());
            cargar(corredor.getNumero());
            JOptionPane.showMessageDialog(this,
                    String.format("Km totales de %s: %.2f km%n(antes: %.2f km)",
                            corredor.getNombre(), total, anterior),
                    "Calcular", JOptionPane.INFORMATION_MESSAGE);
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }

    /** (Voluntario) Filtra el JTable por el nombre de la carrera. */
    private void filtrar() {
        String texto = txtFiltro.getText().trim();
        if (texto.isEmpty()) {
            ordenador.setRowFilter(null);
        } else {
            ordenador.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 1));
        }
    }

    /** (Voluntario) Exporta el resumen (las carreras visibles) a un CSV. */
    private void exportar() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File("resumen_" + corredor.getUsuario() + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".csv")) {
            destino = new File(destino.getPath() + ".csv");
        }
        // Solo las carreras que se ven (respeta el filtro)
        List<Carrera> visibles = new ArrayList<>();
        List<Carrera> todas = new ArrayList<>(carreras);
        for (int i = 0; i < tabla.getRowCount(); i++) {
            visibles.add(todas.get(tabla.convertRowIndexToModel(i)));
        }
        try {
            ExportadorCSV.exportar(Path.of(destino.getPath()), corredor, visibles);
            Mensajes.informacion(this, "Resumen exportado a\n" + destino.getAbsolutePath());
        } catch (DAOException ex) {
            Mensajes.error(this, ex.getMessage());
        }
    }
}
