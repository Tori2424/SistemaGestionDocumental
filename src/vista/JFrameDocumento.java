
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
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.Documento;
import servicio.GestorDocumentalService;
import util.Catalogos;
import util.Validador;

public class JFrameDocumento extends JFrame {

    private final GestorDocumentalService servicio;
    private final JFramePrincipal principal;

    private JTextField txtCodigo;
    private JTextField txtTitulo;
    private JComboBox<String> cmbArea;
    private JComboBox<String> cmbTipo;
    private JComboBox<String> cmbResponsable;
    private JTextField txtVersion;
    private JTextField txtEstado;
    private JTextArea txtContenido;
    private JTable tablaDocumentos;
    private DefaultTableModel modeloTabla;

    public JFrameDocumento(GestorDocumentalService servicio, JFramePrincipal principal) {
        this.servicio = servicio;
        this.principal = principal;
        inicializarComponentes();
        cargarTablaDocumentos();
    }

    private void inicializarComponentes() {
        setTitle("Módulo de Documentos - Registro, Actualización y Baja Lógica");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Documento"));
        panelFormulario.setPreferredSize(new Dimension(410, 560));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCodigo = new JTextField(15);
        txtTitulo = new JTextField(15);
        cmbArea = new JComboBox<>(Catalogos.AREAS);
        cmbTipo = new JComboBox<>(Catalogos.TIPOS_DOCUMENTO);
        cmbResponsable = new JComboBox<>(Catalogos.RESPONSABLES);
        txtVersion = new JTextField("v1.0", 15);
        txtEstado = new JTextField("Borrador", 15);
        txtEstado.setEditable(false);

        txtContenido = new JTextArea(5, 15);
        txtContenido.setLineWrap(true);
        txtContenido.setWrapStyleWord(true);

        agregarFilaFormulario(panelFormulario, gbc, 0, "Código (DOC-0001):", txtCodigo);
        agregarFilaFormulario(panelFormulario, gbc, 1, "Título (5-120 car.):", txtTitulo);
        agregarFilaFormulario(panelFormulario, gbc, 2, "Área:", cmbArea);
        agregarFilaFormulario(panelFormulario, gbc, 3, "Tipo Documental:", cmbTipo);
        agregarFilaFormulario(panelFormulario, gbc, 4, "Responsable:", cmbResponsable);
        agregarFilaFormulario(panelFormulario, gbc, 5, "Versión Inicial:", txtVersion);
        agregarFilaFormulario(panelFormulario, gbc, 6, "Estado Actual:", txtEstado);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.weightx = 0.35;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelFormulario.add(new JLabel("Contenido Descriptivo:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.weightx = 0.65;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panelFormulario.add(new JScrollPane(txtContenido), gbc);

        JPanel panelBotonesForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.insets = new Insets(4, 4, 4, 4);
        gbcBtn.fill = GridBagConstraints.HORIZONTAL;
        gbcBtn.weightx = 0.5;

        JButton btnRegistrar = new JButton("Registrar Nuevo");
        JButton btnActualizar = new JButton("Actualizar Metadatos");
        JButton btnEliminarLogico = new JButton("Dar de Baja (Obsoleto)");
        JButton btnLimpiar = new JButton("Limpiar Formulario");

        btnRegistrar.addActionListener(e -> registrarDocumento());
        btnActualizar.addActionListener(e -> actualizarDocumento());
        btnEliminarLogico.addActionListener(e -> darDeBajaLogica());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        gbcBtn.gridx = 0;
        gbcBtn.gridy = 0;
        panelBotonesForm.add(btnRegistrar, gbcBtn);
        gbcBtn.gridx = 1;
        panelBotonesForm.add(btnActualizar, gbcBtn);
        gbcBtn.gridx = 0;
        gbcBtn.gridy = 1;
        panelBotonesForm.add(btnEliminarLogico, gbcBtn);
        gbcBtn.gridx = 1;
        panelBotonesForm.add(btnLimpiar, gbcBtn);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelFormulario.add(panelBotonesForm, gbc);

        JPanel panelTabla = new JPanel(new BorderLayout(6, 6));
        panelTabla.setBorder(BorderFactory.createTitledBorder("Documentos Indexados en el Árbol AVL (Recorrido Inorden)"));

        String[] columnas = {"Código", "Título", "Área", "Tipo", "Responsable", "Versión", "Estado", "Creación"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaDocumentos = new JTable(modeloTabla);
        tablaDocumentos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaDocumentos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaDocumentos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        tablaDocumentos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaDocumentos.getSelectedRow() != -1) {
                cargarDocumentoSeleccionado();
            }
        });

        panelTabla.add(new JScrollPane(tablaDocumentos), BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVolver = new JButton("Volver al Menú Principal");
        btnVolver.addActionListener(e -> {
            principal.actualizarResumen();
            dispose();
        });
        panelInferior.add(btnVolver);

        add(panelFormulario, BorderLayout.WEST);
        add(panelTabla, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private void agregarFilaFormulario(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component componente) {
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

    private void registrarDocumento() {
        try {
            servicio.registrarDocumento(
                    txtCodigo.getText(),
                    txtTitulo.getText(),
                    (String) cmbArea.getSelectedItem(),
                    (String) cmbTipo.getSelectedItem(),
                    (String) cmbResponsable.getSelectedItem(),
                    txtVersion.getText(),
                    txtContenido.getText()
            );
            cargarTablaDocumentos();
            principal.actualizarResumen();
            JOptionPane.showMessageDialog(this, "Documento registrado correctamente en el Árbol AVL en estado Borrador.", "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarDocumento() {
        try {
            servicio.actualizarDocumento(
                    txtCodigo.getText(),
                    txtTitulo.getText(),
                    (String) cmbArea.getSelectedItem(),
                    (String) cmbTipo.getSelectedItem(),
                    (String) cmbResponsable.getSelectedItem(),
                    txtContenido.getText()
            );
            cargarTablaDocumentos();
            principal.actualizarResumen();
            JOptionPane.showMessageDialog(this, "Metadatos y contenido actualizados correctamente.", "Actualización Exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Actualizar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void darDeBajaLogica() {
        String codigo = txtCodigo.getText();
        if (!Validador.esTextoValido(codigo)) {
            JOptionPane.showMessageDialog(this, "Seleccione o ingrese el código del documento a dar de baja.", "Dato Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String motivo = JOptionPane.showInputDialog(this, "Ingrese el motivo de la baja lógica (mínimo 15 caracteres):", "Baja Lógica de Documento", JOptionPane.QUESTION_MESSAGE);
        if (motivo == null) {
            return;
        }
        try {
            servicio.eliminarDocumentoLogico(codigo, (String) cmbResponsable.getSelectedItem(), motivo);
            cargarTablaDocumentos();
            principal.actualizarResumen();
            txtEstado.setText("Obsoleto");
            JOptionPane.showMessageDialog(this, "El documento pasó a estado Obsoleto conservando su historial de versiones.", "Baja Lógica Aplicada", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en Baja Lógica", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarDocumentoSeleccionado() {
        int fila = tablaDocumentos.getSelectedRow();
        String codigo = (String) modeloTabla.getValueAt(fila, 0);
        Documento doc = servicio.buscarDocumentoPorCodigo(codigo);
        if (doc != null) {
            txtCodigo.setText(doc.getCodigo());
            txtCodigo.setEditable(false);
            txtTitulo.setText(doc.getTitulo());
            cmbArea.setSelectedItem(doc.getArea());
            cmbTipo.setSelectedItem(doc.getTipo());
            cmbResponsable.setSelectedItem(doc.getResponsable());
            txtVersion.setText(doc.getVersionActual());
            txtVersion.setEditable(false);
            txtEstado.setText(doc.getEstado());
            txtContenido.setText(doc.getContenido());
        }
    }

    private void limpiarFormulario() {
        tablaDocumentos.clearSelection();
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtTitulo.setText("");
        cmbArea.setSelectedIndex(0);
        cmbTipo.setSelectedIndex(0);
        cmbResponsable.setSelectedIndex(0);
        txtVersion.setText("v1.0");
        txtVersion.setEditable(true);
        txtEstado.setText("Borrador");
        txtContenido.setText("");
    }

    private void cargarTablaDocumentos() {
        modeloTabla.setRowCount(0);
        Documento[] documentos = servicio.obtenerTodosOrdenadosPorCodigo();
        for (Documento doc : documentos) {
            modeloTabla.addRow(new Object[]{
                doc.getCodigo(),
                doc.getTitulo(),
                doc.getArea(),
                doc.getTipo(),
                doc.getResponsable(),
                doc.getVersionActual(),
                doc.getEstado(),
                Validador.formatearFecha(doc.getFechaCreacion())
            });
        }
    }
}
