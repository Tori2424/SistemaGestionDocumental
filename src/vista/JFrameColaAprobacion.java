
package vista;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.Documento;
import modelo.SolicitudAprobacion;
import servicio.GestorDocumentalService;
import util.Catalogos;
import util.Validador;



public class JFrameColaAprobacion extends JFrame {

    private final GestorDocumentalService servicio;
    private final JFramePrincipal principal;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    

    private JComboBox<String> cmbDocumentoEnviar;
    private JComboBox<String> cmbPrioridad;
    private JComboBox<String> cmbSolicitante;
    private JTable tablaCola;
    private DefaultTableModel modeloTabla;
    private JLabel lblSiguienteFrente;
    private JComboBox<String> cmbRevisor;
    private JTextField txtFechaAtencion;
    private JTextArea txtComentarioRevision;

    public JFrameColaAprobacion(GestorDocumentalService servicio, JFramePrincipal principal) {
        this.servicio = servicio;
        this.principal = principal;
        inicializarComponentes();
        cargarSelectorDocumentos();
        cargarTablaCola();
    }

    private void inicializarComponentes() {
        setTitle("Módulo de Aprobaciones - Cola Ordenada por Prioridad y Fecha");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1120, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelEnvio = new JPanel(new GridBagLayout());
        panelEnvio.setBorder(BorderFactory.createTitledBorder("1. Enviar Documento a Cola"));
        panelEnvio.setPreferredSize(new Dimension(370, 560));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbDocumentoEnviar = new JComboBox<>();
        cmbPrioridad = new JComboBox<>(Catalogos.PRIORIDADES);
        cmbSolicitante = new JComboBox<>(Catalogos.RESPONSABLES);

        agregarFila(panelEnvio, gbc, 0, "Documento:", cmbDocumentoEnviar);
        agregarFila(panelEnvio, gbc, 1, "Prioridad:", cmbPrioridad);
        agregarFila(panelEnvio, gbc, 2, "Solicitante:", cmbSolicitante);

        JButton btnEnviarCola = new JButton("Encolar Solicitud de Aprobación");
        btnEnviarCola.addActionListener(e -> enviarACola());

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panelEnvio.add(btnEnviarCola, gbc);

        gbc.gridy = 4;
        gbc.weighty = 1.0;
        panelEnvio.add(new JLabel("<html><body style='width:260px;color:#444444;'>Nota: La cola ordena automáticamente primero por prioridad (Alta, Media, Baja) y luego por orden de llegada (FIFO).</body></html>"), gbc);

        JPanel panelDerecho = new JPanel(new BorderLayout(8, 8));

        JPanel panelTablaCola = new JPanel(new BorderLayout(4, 4));
        panelTablaCola.setBorder(BorderFactory.createTitledBorder("Solicitudes Pendientes en ColaAprobacion (Seleccione la fila FRENTE para atender)"));

        String[] columnas = {"Orden", "ID Solicitud", "Código", "Documento", "Prioridad", "Solicitante", "Fecha Solicitud", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        
        tablaCola = new JTable(modeloTabla);
        tablaCola.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCola.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaCola.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        panelTablaCola.add(new JScrollPane(tablaCola), BorderLayout.CENTER);

        JPanel panelAtencion = new JPanel(new GridBagLayout());
        panelAtencion.setBorder(BorderFactory.createTitledBorder("2. Atender Siguiente Solicitud (Frente de la Cola)"));
        GridBagConstraints gbcAt = new GridBagConstraints();
        gbcAt.insets = new Insets(5, 6, 5, 6);
        gbcAt.fill = GridBagConstraints.HORIZONTAL;

        lblSiguienteFrente = new JLabel("Sin solicitudes pendientes");
        lblSiguienteFrente.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cmbRevisor = new JComboBox<>(Catalogos.RESPONSABLES);
        txtFechaAtencion = new JTextField(Validador.formatearFecha(LocalDateTime.now()), 14);
        JButton btnFechaActual = new JButton("Ahora");
        btnFechaActual.addActionListener(e -> txtFechaAtencion.setText(Validador.formatearFecha(LocalDateTime.now())));

        JPanel panelFecha = new JPanel(new BorderLayout(4, 0));
        panelFecha.add(txtFechaAtencion, BorderLayout.CENTER);
        panelFecha.add(btnFechaActual, BorderLayout.EAST);

        txtComentarioRevision = new JTextArea(3, 25);
        txtComentarioRevision.setLineWrap(true);
        txtComentarioRevision.setWrapStyleWord(true);

        gbcAt.gridx = 0;
        gbcAt.gridy = 0;
        gbcAt.weightx = 0.25;
        panelAtencion.add(new JLabel("Frente de Cola:"), gbcAt);

        gbcAt.gridx = 1;
        gbcAt.gridwidth = 3;
        gbcAt.weightx = 0.75;
        panelAtencion.add(lblSiguienteFrente, gbcAt);

        gbcAt.gridwidth = 1;
        gbcAt.gridx = 0;
        gbcAt.gridy = 1;
        gbcAt.weightx = 0.2;
        panelAtencion.add(new JLabel("Revisor:"), gbcAt);

        gbcAt.gridx = 1;
        gbcAt.weightx = 0.3;
        panelAtencion.add(cmbRevisor, gbcAt);

        gbcAt.gridx = 2;
        gbcAt.weightx = 0.2;
        panelAtencion.add(new JLabel("Fecha Atención:"), gbcAt);

        gbcAt.gridx = 3;
        gbcAt.weightx = 0.3;
        panelAtencion.add(panelFecha, gbcAt);

        gbcAt.gridx = 0;
        gbcAt.gridy = 2;
        gbcAt.weightx = 0.2;
        gbcAt.anchor = GridBagConstraints.NORTHWEST;
        panelAtencion.add(new JLabel("Comentario / Obs.:"), gbcAt);

        gbcAt.gridx = 1;
        gbcAt.gridwidth = 3;
        gbcAt.weightx = 0.8;
        panelAtencion.add(new JScrollPane(txtComentarioRevision), gbcAt);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        JButton btnAprobar = new JButton("Aprobar Solicitud (Publicar)");
        JButton btnObservar = new JButton("Observar Solicitud (Mín. 15 car.)");

        btnAprobar.addActionListener(e -> procesarSolicitud(true));
        btnObservar.addActionListener(e -> procesarSolicitud(false));

        panelAcciones.add(btnAprobar);
        panelAcciones.add(btnObservar);

        gbcAt.gridx = 0;
        gbcAt.gridy = 3;
        gbcAt.gridwidth = 4;
        panelAtencion.add(panelAcciones, gbcAt);

        panelDerecho.add(panelTablaCola, BorderLayout.CENTER);
        panelDerecho.add(panelAtencion, BorderLayout.SOUTH);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVolver = new JButton("Volver al Menú Principal");
        btnVolver.addActionListener(e -> {
            principal.actualizarResumen();
            dispose();
        });
        panelInferior.add(btnVolver);

        add(panelEnvio, BorderLayout.WEST);
        add(panelDerecho, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component componente) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.35;
        gbc.gridwidth = 1;
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(componente, gbc);
    }

    private void cargarSelectorDocumentos() {
        cmbDocumentoEnviar.removeAllItems();
        Documento[] docs = servicio.obtenerTodosOrdenadosPorCodigo();
        for (Documento doc : docs) {
            cmbDocumentoEnviar.addItem(doc.getCodigo() + " - " + doc.getTitulo() + " [" + doc.getEstado() + "]");
        }
    }
    
    

    private String obtenerCodigoDocumentoSeleccionado() {
        Object seleccionado = cmbDocumentoEnviar.getSelectedItem();
        if (seleccionado == null) {
            return null;
        }
        String texto = seleccionado.toString();
        int separador = texto.indexOf(" - ");
        return separador > 0 ? texto.substring(0, separador).trim() : texto.trim();
    }

    private void cargarTablaCola() {
        modeloTabla.setRowCount(0);
        SolicitudAprobacion[] pendientes = servicio.obtenerSolicitudesPendientes();
        for (int i = 0; i < pendientes.length; i++) {
            SolicitudAprobacion s = pendientes[i];
            String posicion = (i == 0) ? "FRENTE (1)" : String.valueOf(i + 1);
            modeloTabla.addRow(new Object[]{
                posicion,
                s.getIdSolicitud(),
                s.getCodigoDocumento(),
                s.getTituloDocumento(),
                s.getPrioridad(),
                s.getSolicitante(),
                Validador.formatearFecha(s.getFechaSolicitud()),
                s.getEstadoSolicitud()
            });
        }

        SolicitudAprobacion frente = servicio.verSiguienteSolicitud();
        if (frente != null) {
            lblSiguienteFrente.setText(frente.getIdSolicitud() + " | " + frente.getCodigoDocumento() + " - " + frente.getTituloDocumento() + " (Prioridad: " + frente.getPrioridad() + ")");
            if (tablaCola.getRowCount() > 0) {
                tablaCola.setRowSelectionInterval(0, 0);
            }
        } else {
            lblSiguienteFrente.setText("Sin solicitudes pendientes en cola");
        }
    }

    private void enviarACola() {
        String codigo = obtenerCodigoDocumentoSeleccionado();
        if (codigo == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un documento para enviar a aprobación.", "Dato Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            SolicitudAprobacion solicitud = servicio.enviarAAprobacion(
                    codigo,
                    (String) cmbPrioridad.getSelectedItem(),
                    (String) cmbSolicitante.getSelectedItem()
            );
            cargarSelectorDocumentos();
            cargarTablaCola();
            principal.actualizarResumen();
            JOptionPane.showMessageDialog(this, "Solicitud " + solicitud.getIdSolicitud() + " agregada a la cola en orden de prioridad.", "Solicitud Encolada", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo Encolar", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private void procesarSolicitud(boolean aprobar) {
        SolicitudAprobacion frente = servicio.verSiguienteSolicitud();
        if (frente == null) {
            JOptionPane.showMessageDialog(this, "No existen solicitudes pendientes en la cola.", "Cola Vacía", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int filaSeleccionada = tablaCola.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una solicitud pendiente en la tabla antes de continuar.", "Selección Obligatoria", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (filaSeleccionada != 0) {
            JOptionPane.showMessageDialog(this, "Por disciplina FIFO con prioridad, debe atender primero la solicitud ubicada en el FRENTE de la cola (" + frente.getIdSolicitud() + ").", "Orden de Atención", JOptionPane.WARNING_MESSAGE);
            tablaCola.setRowSelectionInterval(0, 0);
            return;
        }

        LocalDateTime fechaAtencion;
        try {
            fechaAtencion = LocalDateTime.parse(txtFechaAtencion.getText().trim(), FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use dd/MM/yyyy HH:mm (ejemplo: 02/12/2026 14:30).", "Formato de Fecha", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            SolicitudAprobacion atendida = servicio.atenderSiguienteSolicitud(
                    aprobar,
                    (String) cmbRevisor.getSelectedItem(),
                    txtComentarioRevision.getText(),
                    fechaAtencion
            );
            txtComentarioRevision.setText("");
            txtFechaAtencion.setText(Validador.formatearFecha(LocalDateTime.now()));
            cargarSelectorDocumentos();
            cargarTablaCola();
            principal.actualizarResumen();
            String accion = aprobar ? "APROBADA (Documento Publicado)" : "OBSERVADA (Documento devuelto a Observado)";
            JOptionPane.showMessageDialog(this, "Solicitud " + atendida.getIdSolicitud() + " procesada: " + accion + ".", "Atención Completada", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Atender Solicitud", JOptionPane.ERROR_MESSAGE);
        }
    }
}


