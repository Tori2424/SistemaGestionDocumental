
package vista;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.ComentarioRevision;
import modelo.Documento;
import servicio.GestorDocumentalService;
import util.Catalogos;
import util.Validador;

public class JFrameComentarios extends JFrame {

    private final GestorDocumentalService servicio;
    private final JFramePrincipal principal;

    private JComboBox<String> cmbDocumentos;
    private JLabel lblEstadoDocumento;
    private JComboBox<String> cmbRevisor;
    private JComboBox<String> cmbTipoComentario;
    private JTextArea txtNuevoComentario;
    private JTable tablaComentarios;
    private DefaultTableModel modeloTabla;
    private JTextArea txtDetalleSeleccionado;

    public JFrameComentarios(GestorDocumentalService servicio, JFramePrincipal principal) {
        this.servicio = servicio;
        this.principal = principal;
        inicializarComponentes();
        cargarSelectorDocumentos();
    }

    private void inicializarComponentes() {
        setTitle("Módulo de Comentarios - Lista Enlazada de Observaciones");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1060, 610);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelIzquierdo = new JPanel(new GridBagLayout());
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder("Registrar Observación o Respuesta"));
        panelIzquierdo.setPreferredSize(new Dimension(410, 550));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbDocumentos = new JComboBox<>();
        cmbDocumentos.addActionListener(e -> cargarComentariosDocumento());

        lblEstadoDocumento = new JLabel("-");
        lblEstadoDocumento.setFont(new Font("Segoe UI", Font.BOLD, 12));

        cmbRevisor = new JComboBox<>(Catalogos.RESPONSABLES);
        cmbTipoComentario = new JComboBox<>(new String[]{"Observación", "Corrección", "Revisión", "Nota"});

        txtNuevoComentario = new JTextArea(6, 15);
        txtNuevoComentario.setLineWrap(true);
        txtNuevoComentario.setWrapStyleWord(true);

        agregarFila(panelIzquierdo, gbc, 0, "Documento:", cmbDocumentos);
        agregarFila(panelIzquierdo, gbc, 1, "Estado Actual:", lblEstadoDocumento);
        agregarFila(panelIzquierdo, gbc, 2, "Revisor / Autor:", cmbRevisor);
        agregarFila(panelIzquierdo, gbc, 3, "Tipo Registro:", cmbTipoComentario);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.35;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelIzquierdo.add(new JLabel("Comentario (mín. 15 car.):"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 0.65;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panelIzquierdo.add(new JScrollPane(txtNuevoComentario), gbc);

        JButton btnAgregar = new JButton("Agregar a Lista Enlazada");
        btnAgregar.addActionListener(e -> registrarComentario());

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelIzquierdo.add(btnAgregar, gbc);

        JPanel panelDerecho = new JPanel(new BorderLayout(8, 8));
        panelDerecho.setBorder(BorderFactory.createTitledBorder("Nodos de ListaComentarios (Orden Cronológico de Inserción)"));

        String[] columnas = {"N°", "Fecha y Hora", "Tipo", "Revisor", "Comentario"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaComentarios = new JTable(modeloTabla);
        tablaComentarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaComentarios.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaComentarios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaComentarios.getColumnModel().getColumn(0).setMaxWidth(45);
        tablaComentarios.getColumnModel().getColumn(1).setPreferredWidth(120);
        tablaComentarios.getColumnModel().getColumn(2).setPreferredWidth(110);
        tablaComentarios.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaComentarios.getColumnModel().getColumn(4).setPreferredWidth(260);

        tablaComentarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaComentarios.getSelectedRow() != -1) {
                int fila = tablaComentarios.getSelectedRow();
                txtDetalleSeleccionado.setText(modeloTabla.getValueAt(fila, 4).toString());
            }
        });

        JPanel panelDetalle = new JPanel(new BorderLayout(4, 4));
        panelDetalle.setBorder(BorderFactory.createTitledBorder("Lectura Completa del Comentario Seleccionado"));
        txtDetalleSeleccionado = new JTextArea(4, 20);
        txtDetalleSeleccionado.setEditable(false);
        txtDetalleSeleccionado.setLineWrap(true);
        txtDetalleSeleccionado.setWrapStyleWord(true);
        panelDetalle.add(new JScrollPane(txtDetalleSeleccionado), BorderLayout.CENTER);

        panelDerecho.add(new JScrollPane(tablaComentarios), BorderLayout.CENTER);
        panelDerecho.add(panelDetalle, BorderLayout.SOUTH);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVolver = new JButton("Volver al Menú Principal");
        btnVolver.addActionListener(e -> {
            principal.actualizarResumen();
            dispose();
        });
        panelInferior.add(btnVolver);

        add(panelIzquierdo, BorderLayout.WEST);
        add(panelDerecho, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component componente) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.35;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(componente, gbc);
    }

    private void cargarSelectorDocumentos() {
        cmbDocumentos.removeAllItems();
        Documento[] docs = servicio.obtenerTodosOrdenadosPorCodigo();
        for (Documento doc : docs) {
            cmbDocumentos.addItem(doc.getCodigo() + " - " + doc.getTitulo());
        }
        if (cmbDocumentos.getItemCount() > 0) {
            cmbDocumentos.setSelectedIndex(0);
        }
    }

    private String obtenerCodigoSeleccionado() {
        Object seleccionado = cmbDocumentos.getSelectedItem();
        if (seleccionado == null) {
            return null;
        }
        String texto = seleccionado.toString();
        int separador = texto.indexOf(" - ");
        return separador > 0 ? texto.substring(0, separador).trim() : texto.trim();
    }

    private void cargarComentariosDocumento() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo == null) {
            return;
        }
        Documento doc = servicio.buscarDocumentoPorCodigo(codigo);
        if (doc == null) {
            return;
        }

        lblEstadoDocumento.setText(doc.getEstado());
        txtDetalleSeleccionado.setText("");
        modeloTabla.setRowCount(0);

        ComentarioRevision[] comentarios = doc.getComentarios().obtenerTodos();
        for (int i = 0; i < comentarios.length; i++) {
            ComentarioRevision c = comentarios[i];
            modeloTabla.addRow(new Object[]{
                i + 1,
                Validador.formatearFecha(c.getFecha()),
                c.getTipo(),
                c.getRevisor(),
                c.getComentario()
            });
        }
    }

    private void registrarComentario() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un documento del listado.", "Dato Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            servicio.registrarComentario(
                    codigo,
                    (String) cmbRevisor.getSelectedItem(),
                    (String) cmbTipoComentario.getSelectedItem(),
                    txtNuevoComentario.getText()
            );
            txtNuevoComentario.setText("");
            cargarComentariosDocumento();
            principal.actualizarResumen();
            JOptionPane.showMessageDialog(this, "Comentario agregado al final de la lista enlazada correctamente.", "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }
}

