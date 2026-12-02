
package vista;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import modelo.Documento;
import modelo.VersionDocumento;
import servicio.GestorDocumentalService;
import util.Validador;

public class JFrameBusquedaDocumento extends JFrame {

    private final GestorDocumentalService servicio;
    private final JFramePrincipal principal;

    private JTextField txtCodigoBuscar;
    private JLabel lblCodigo;
    private JLabel lblTitulo;
    private JLabel lblAreaTipo;
    private JLabel lblResponsable;
    private JLabel lblVersionEstado;
    private JLabel lblFechas;
    private JLabel lblPilaInfo;
    private JLabel lblComentariosInfo;
    private JTextArea txtContenido;
    private JTextArea txtRecorridoAVL;
    private JPanel panelRecorridos;

    public JFrameBusquedaDocumento(GestorDocumentalService servicio, JFramePrincipal principal) {
        this.servicio = servicio;
        this.principal = principal;
        inicializarComponentes();
        mostrarRecorrido("INORDEN");
    }

    private void inicializarComponentes() {
        setTitle("Módulo de Búsqueda y Recorridos - Árbol Balanceado AVL");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Búsqueda Logarítmica O(log n) por Código en Árbol AVL"));

        txtCodigoBuscar = new JTextField(14);
        txtCodigoBuscar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JButton btnBuscar = new JButton("Buscar en AVL");
        btnBuscar.addActionListener(e -> buscarDocumento());

        panelSuperior.add(new JLabel("Código de Documento (ej. DOC-0030):"));
        panelSuperior.add(txtCodigoBuscar);
        panelSuperior.add(btnBuscar);

        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 12, 0));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JPanel panelResultado = new JPanel(new GridBagLayout());
        panelResultado.setBorder(BorderFactory.createTitledBorder("Resultado de Consulta en Nodo AVL"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblCodigo = crearValorDetalle();
        lblTitulo = crearValorDetalle();
        lblAreaTipo = crearValorDetalle();
        lblResponsable = crearValorDetalle();
        lblVersionEstado = crearValorDetalle();
        lblFechas = crearValorDetalle();
        lblPilaInfo = crearValorDetalle();
        lblComentariosInfo = crearValorDetalle();

        txtContenido = new JTextArea(5, 20);
        txtContenido.setEditable(false);
        txtContenido.setLineWrap(true);
        txtContenido.setWrapStyleWord(true);

        agregarFilaDetalle(panelResultado, gbc, 0, "Código:", lblCodigo);
        agregarFilaDetalle(panelResultado, gbc, 1, "Título:", lblTitulo);
        agregarFilaDetalle(panelResultado, gbc, 2, "Área / Tipo:", lblAreaTipo);
        agregarFilaDetalle(panelResultado, gbc, 3, "Responsable:", lblResponsable);
        agregarFilaDetalle(panelResultado, gbc, 4, "Versión / Estado:", lblVersionEstado);
        agregarFilaDetalle(panelResultado, gbc, 5, "Creación / Aprob.:", lblFechas);
        agregarFilaDetalle(panelResultado, gbc, 6, "Pila Versiones:", lblPilaInfo);
        agregarFilaDetalle(panelResultado, gbc, 7, "Lista Comentarios:", lblComentariosInfo);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.weightx = 0.32;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelResultado.add(new JLabel("Contenido:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 8;
        gbc.weightx = 0.68;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panelResultado.add(new JScrollPane(txtContenido), gbc);

        panelRecorridos = new JPanel(new BorderLayout(6, 6));
        panelRecorridos.setBorder(BorderFactory.createTitledBorder("Recorridos del Árbol AVL (Inorden)"));

        JPanel panelBotonesRecorrido = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnInorden = new JButton("Inorden (Ordenado)");
        JButton btnPreorden = new JButton("Preorden (Raíz-Izq-Der)");
        JButton btnPostorden = new JButton("Postorden (Izq-Der-Raíz)");

        btnInorden.addActionListener(e -> mostrarRecorrido("INORDEN"));
        btnPreorden.addActionListener(e -> mostrarRecorrido("PREORDEN"));
        btnPostorden.addActionListener(e -> mostrarRecorrido("POSTORDEN"));

        panelBotonesRecorrido.add(btnInorden);
        panelBotonesRecorrido.add(btnPreorden);
        panelBotonesRecorrido.add(btnPostorden);

        txtRecorridoAVL = new JTextArea();
        txtRecorridoAVL.setEditable(false);
        txtRecorridoAVL.setFont(new Font("Consolas", Font.PLAIN, 12));

        panelRecorridos.add(panelBotonesRecorrido, BorderLayout.NORTH);
        panelRecorridos.add(new JScrollPane(txtRecorridoAVL), BorderLayout.CENTER);

        panelCentral.add(panelResultado);
        panelCentral.add(panelRecorridos);
        add(panelCentral, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVolver = new JButton("Volver al Menú Principal");
        btnVolver.addActionListener(e -> {
            principal.actualizarResumen();
            dispose();
        });
        panelInferior.add(btnVolver);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JLabel crearValorDetalle() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }

    private void agregarFilaDetalle(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JLabel valor) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.32;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.68;
        panel.add(valor, gbc);
    }

    private void buscarDocumento() {
        try {
            Documento doc = servicio.buscarDocumentoPorCodigo(txtCodigoBuscar.getText());
            if (doc == null) {
                limpiarDetalle();
                JOptionPane.showMessageDialog(this, "No existe ningún documento con ese código en el Árbol AVL.", "Sin Resultados", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            lblCodigo.setText(doc.getCodigo());
            lblTitulo.setText(doc.getTitulo());
            lblAreaTipo.setText(doc.getArea() + " / " + doc.getTipo());
            lblResponsable.setText(doc.getResponsable());
            lblVersionEstado.setText(doc.getVersionActual() + "  [" + doc.getEstado() + "]");
            lblFechas.setText("Creado: " + Validador.formatearFecha(doc.getFechaCreacion()) + " | Aprob.: " + Validador.formatearFecha(doc.getFechaAprobacion()));

            VersionDocumento cima = doc.getHistorialVersiones().verCima();
            String textoCima = (cima != null) ? " (Cima: " + cima.getNumeroVersion() + ")" : " (Vacía)";
            lblPilaInfo.setText(doc.getHistorialVersiones().getTamanio() + " versiones previas" + textoCima);
            lblComentariosInfo.setText(doc.getComentarios().getTamanio() + " registros en lista enlazada");
            txtContenido.setText(doc.getContenido());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Formato Inválido", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarDetalle() {
        lblCodigo.setText("-");
        lblTitulo.setText("-");
        lblAreaTipo.setText("-");
        lblResponsable.setText("-");
        lblVersionEstado.setText("-");
        lblFechas.setText("-");
        lblPilaInfo.setText("-");
        lblComentariosInfo.setText("-");
        txtContenido.setText("");
    }

    private void mostrarRecorrido(String tipo) {
        switch (tipo) {
            case "PREORDEN" -> {
                panelRecorridos.setBorder(BorderFactory.createTitledBorder("Recorridos del Árbol AVL (Preorden)"));
                txtRecorridoAVL.setText(servicio.obtenerRecorridoPreorden());
            }
            case "POSTORDEN" -> {
                panelRecorridos.setBorder(BorderFactory.createTitledBorder("Recorridos del Árbol AVL (Postorden)"));
                txtRecorridoAVL.setText(servicio.obtenerRecorridoPostorden());
            }
            default -> {
                panelRecorridos.setBorder(BorderFactory.createTitledBorder("Recorridos del Árbol AVL (Inorden)"));
                txtRecorridoAVL.setText(servicio.obtenerRecorridoInorden());
            }
        }
    }
}
