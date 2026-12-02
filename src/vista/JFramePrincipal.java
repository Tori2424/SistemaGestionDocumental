package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.Documento;
import servicio.GestorDocumentalService;

public class JFramePrincipal extends JFrame {
    

    private final GestorDocumentalService servicio;
    private JLabel lblTotalDocumentos;
    private JLabel lblPendientesCola;
    private JLabel lblPublicados;
    private JLabel lblObservados;
    private JLabel lblObsoletos;
    private JTextArea txtRotacionesAVL;

    public JFramePrincipal() {
        this.servicio = new GestorDocumentalService();
        inicializarComponentes();
        actualizarResumen();
    }

    private void inicializarComponentes() {
        setTitle("Sistema de Gestión Documental, Versiones y Aprobaciones Internas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(new Color(25, 45, 75));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lblTitulo = new JLabel("GESTIÓN DOCUMENTAL, VERSIONES Y APROBACIONES INTERNAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Plataforma de Trazabilidad Documental y Control de Versiones");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(205, 220, 240));

        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(lblSubtitulo, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 16, 0));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel panelModulos = new JPanel(new GridLayout(3, 2, 12, 12));
        panelModulos.setBorder(BorderFactory.createTitledBorder("Módulos del Sistema"));

        
        JButton btnDocumentos = crearBotonModulo("1. Documentos", "Registro, edición y baja lógica en AVL", new Color(36, 99, 165));
        JButton btnVersiones = crearBotonModulo("2. Versiones (Pila)", "Apilar, historial y restauración LIFO", new Color(46, 125, 115));
        JButton btnAprobaciones = crearBotonModulo("3. Aprobaciones (Cola)", "Envío y atención por prioridad y fecha", new Color(180, 105, 25));
        JButton btnComentarios = crearBotonModulo("4. Comentarios (Lista)", "Observaciones en lista enlazada", new Color(115, 75, 155));
        JButton btnBusqueda = crearBotonModulo("5. Búsqueda y Recorridos", "Consulta AVL, Inorden, Pre y Postorden", new Color(55, 85, 120));
        JButton btnReportes = crearBotonModulo("6. Reportes Documentales", "Tabla filtrable por área, tipo y estado", new Color(75, 110, 65));

        btnDocumentos.addActionListener(e -> abrirModulo(new JFrameDocumento(servicio, this)));
        btnVersiones.addActionListener(e -> abrirModulo(new JFrameVersiones(servicio, this)));
        btnAprobaciones.addActionListener(e -> abrirModulo(new JFrameColaAprobacion(servicio, this)));
        btnComentarios.addActionListener(e -> abrirModulo(new JFrameComentarios(servicio, this)));
        btnBusqueda.addActionListener(e -> abrirModulo(new JFrameBusquedaDocumento(servicio, this)));
        btnReportes.addActionListener(e -> abrirModulo(new JFrameReportesDocumentales(servicio, this)));

        panelModulos.add(btnDocumentos);
        panelModulos.add(btnVersiones);
        panelModulos.add(btnAprobaciones);
        panelModulos.add(btnComentarios);
        panelModulos.add(btnBusqueda);
        panelModulos.add(btnReportes);

        JPanel panelDerecho = new JPanel(new BorderLayout(0, 12));

        JPanel panelIndicadores = new JPanel(new GridLayout(5, 2, 8, 6));
        panelIndicadores.setBorder(BorderFactory.createTitledBorder("Estado Actual del Repositorio"));

        lblTotalDocumentos = crearValorIndicador();
        lblPendientesCola = crearValorIndicador();
        lblPublicados = crearValorIndicador();
        lblObservados = crearValorIndicador();
        lblObsoletos = crearValorIndicador();

        panelIndicadores.add(new JLabel("  Total documentos indexados en AVL:"));
        panelIndicadores.add(lblTotalDocumentos);
        panelIndicadores.add(new JLabel("  Solicitudes pendientes en Cola:"));
        panelIndicadores.add(lblPendientesCola);
        panelIndicadores.add(new JLabel("  Documentos en estado Publicado:"));
        panelIndicadores.add(lblPublicados);
        panelIndicadores.add(new JLabel("  Documentos en estado Observado:"));
        panelIndicadores.add(lblObservados);
        panelIndicadores.add(new JLabel("  Documentos dados de baja (Obsoleto):"));
        panelIndicadores.add(lblObsoletos);

        JPanel panelAVL = new JPanel(new BorderLayout(6, 6));
        panelAVL.setBorder(BorderFactory.createTitledBorder("Bitácora de Balanceo y Rotaciones del Árbol AVL"));

        txtRotacionesAVL = new JTextArea();
        txtRotacionesAVL.setEditable(false);
        txtRotacionesAVL.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtRotacionesAVL.setLineWrap(true);
        txtRotacionesAVL.setWrapStyleWord(true);

        JButton btnLimpiarLog = new JButton("Limpiar Bitácora de Rotaciones");
        btnLimpiarLog.addActionListener(e -> {
            servicio.limpiarHistorialRotacionesAVL();
            actualizarResumen();
        });

        panelAVL.add(new JScrollPane(txtRotacionesAVL), BorderLayout.CENTER);
        panelAVL.add(btnLimpiarLog, BorderLayout.SOUTH);

        panelDerecho.add(panelIndicadores, BorderLayout.NORTH);
        panelDerecho.add(panelAVL, BorderLayout.CENTER);

        panelCentral.add(panelModulos);
        panelCentral.add(panelDerecho);
        add(panelCentral, BorderLayout.CENTER);

        JLabel lblPie = new JLabel("Seleccione un módulo para operar sobre las estructuras de datos.", SwingConstants.CENTER);
        lblPie.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));
        lblPie.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        add(lblPie, BorderLayout.SOUTH);
    }

    private JButton crearBotonModulo(String titulo, String descripcion, Color colorFondo) {
        JButton boton = new JButton("<html><center><b>" + titulo + "</b><br><span style='font-size:10px;'>" + descripcion + "</span></center></html>");
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JLabel crearValorIndicador() {
        JLabel lbl = new JLabel("0", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(25, 45, 75));
        return lbl;
    }

    private void abrirModulo(JFrame ventana) {
        ventana.setVisible(true);
    }

    public void actualizarResumen() {
        Documento[] docs = servicio.obtenerTodosOrdenadosPorCodigo();
        int publicados = 0;
        int observados = 0;
        int obsoletos = 0;

        for (Documento d : docs) {
            switch (d.getEstado()) {
                case "Publicado" -> publicados++;
                case "Observado" -> observados++;
                case "Obsoleto" -> obsoletos++;
                default -> {
                }
            }
        }

        lblTotalDocumentos.setText(String.valueOf(servicio.getTotalDocumentos()));
        lblPendientesCola.setText(String.valueOf(servicio.getTotalSolicitudesPendientes()));
        lblPublicados.setText(String.valueOf(publicados));
        lblObservados.setText(String.valueOf(observados));
        lblObsoletos.setText(String.valueOf(obsoletos));
        txtRotacionesAVL.setText(servicio.obtenerHistorialRotacionesAVL());
    }

    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new JFramePrincipal().setVisible(true));
    }
}

