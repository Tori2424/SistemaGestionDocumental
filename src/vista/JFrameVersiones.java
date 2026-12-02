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
import modelo.VersionDocumento;
import servicio.GestorDocumentalService;
import util.Catalogos;
import util.Validador;

public class JFrameVersiones extends JFrame {

    private final GestorDocumentalService servicio;
    private final JFramePrincipal principal;

    private JComboBox<String> cmbDocumentos;
    private JLabel lblEstadoActual;
    private JLabel lblVersionActual;
    private JLabel lblCimaPila;
    private JTextField txtNuevaVersion;
    private JTextField txtNuevoTitulo;
    private JComboBox<String> cmbAutor;
    private JComboBox<String> cmbResponsableRestauracion;
    private JTextArea txtNuevoContenido;
    private JTable tablaVersiones;
    private DefaultTableModel modeloTabla;

    public JFrameVersiones(GestorDocumentalService servicio, JFramePrincipal principal) {
        this.servicio = servicio;
        this.principal = principal;
        inicializarComponentes();
        cargarSelectorDocumentos();
    }

    private void inicializarComponentes() {
        setTitle("Módulo de Versiones - Control LIFO mediante Pila Dinámica");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 630);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelIzquierdo = new JPanel(new GridBagLayout());
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder("Gestión de Nueva Versión"));
        panelIzquierdo.setPreferredSize(new Dimension(430, 560));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbDocumentos = new JComboBox<>();
        cmbDocumentos.addActionListener(e -> cargarDetalleDocumentoSeleccionado());

        lblEstadoActual = new JLabel("-");
        lblEstadoActual.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblVersionActual = new JLabel("-");
        lblVersionActual.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCimaPila = new JLabel("Pila vacía");
        lblCimaPila.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        txtNuevaVersion = new JTextField(15);
        txtNuevoTitulo = new JTextField(15);
        cmbAutor = new JComboBox<>(Catalogos.RESPONSABLES);
        txtNuevoContenido = new JTextArea(6, 15);
        txtNuevoContenido.setLineWrap(true);
        txtNuevoContenido.setWrapStyleWord(true);

        agregarFila(panelIzquierdo, gbc, 0, "Documento:", cmbDocumentos);
        agregarFila(panelIzquierdo, gbc, 1, "Estado Actual:", lblEstadoActual);
        agregarFila(panelIzquierdo, gbc, 2, "Versión Vigente:", lblVersionActual);
        agregarFila(panelIzquierdo, gbc, 3, "Cima de la Pila:", lblCimaPila);
        agregarFila(panelIzquierdo, gbc, 4, "Nueva Versión (v1.1):", txtNuevaVersion);
        agregarFila(panelIzquierdo, gbc, 5, "Título Versión:", txtNuevoTitulo);
        agregarFila(panelIzquierdo, gbc, 6, "Autor del Cambio:", cmbAutor);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.weightx = 0.35;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelIzquierdo.add(new JLabel("Contenido Nuevo:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.weightx = 0.65;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panelIzquierdo.add(new JScrollPane(txtNuevoContenido), gbc);

        JButton btnCrearVersion = new JButton("Crear Nueva Versión (Apilar Actual)");
        btnCrearVersion.addActionListener(e -> crearNuevaVersion());

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelIzquierdo.add(btnCrearVersion, gbc);

        JPanel panelDerecho = new JPanel(new BorderLayout(8, 8));
        panelDerecho.setBorder(BorderFactory.createTitledBorder("Historial Apilado en PilaVersiones (De Cima a Base)"));

        String[] columnas = {"Posición", "Versión", "Título", "Autor", "Fecha Registro"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaVersiones = new JTable(modeloTabla);
        tablaVersiones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaVersiones.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaVersiones.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel panelRestaurar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelRestaurar.setBorder(BorderFactory.createTitledBorder("Restauración desde la Cima (Pop / Desapilar)"));
        cmbResponsableRestauracion = new JComboBox<>(Catalogos.RESPONSABLES);
        JButton btnRestaurar = new JButton("Restaurar Versión de la Cima");
        btnRestaurar.addActionListener(e -> restaurarVersion());

        panelRestaurar.add(new JLabel("Responsable:"));
        panelRestaurar.add(cmbResponsableRestauracion);
        panelRestaurar.add(btnRestaurar);

        panelDerecho.add(new JScrollPane(tablaVersiones), BorderLayout.CENTER);
        panelDerecho.add(panelRestaurar, BorderLayout.SOUTH);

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

    private void cargarDetalleDocumentoSeleccionado() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo == null) {
            return;
        }
        Documento doc = servicio.buscarDocumentoPorCodigo(codigo);
        if (doc == null) {
            return;
        }

        lblEstadoActual.setText(doc.getEstado());
        lblVersionActual.setText(doc.getVersionActual());
        txtNuevoTitulo.setText(doc.getTitulo());
        txtNuevoContenido.setText(doc.getContenido());
        cmbAutor.setSelectedItem(doc.getResponsable());

        VersionDocumento cima = doc.getHistorialVersiones().verCima();
        if (cima != null) {
            lblCimaPila.setText(cima.getNumeroVersion() + " (" + Validador.formatearFecha(cima.getFechaCreacion()) + ")");
        } else {
            lblCimaPila.setText("Pila vacía (sin versiones previas)");
        }

        modeloTabla.setRowCount(0);
        VersionDocumento[] historial = doc.getHistorialVersiones().obtenerHistorial();
        for (int i = 0; i < historial.length; i++) {
            VersionDocumento v = historial[i];
            String posicion = (i == 0) ? "CIMA (1)" : String.valueOf(i + 1);
            modeloTabla.addRow(new Object[]{
                posicion,
                v.getNumeroVersion(),
                v.getTitulo(),
                v.getAutor(),
                Validador.formatearFecha(v.getFechaCreacion())
            });
        }
    }

    private void crearNuevaVersion() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un documento del listado.", "Dato Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nuevaVersion = txtNuevaVersion.getText().trim();
        Documento doc = servicio.buscarDocumentoPorCodigo(codigo);
        if (doc != null) {
            VersionDocumento[] historial = doc.getHistorialVersiones().obtenerHistorial();
            for (VersionDocumento v : historial) {
                if (v.getNumeroVersion().equalsIgnoreCase(nuevaVersion)) {
                    JOptionPane.showMessageDialog(this, "La versión " + nuevaVersion + " ya existe dentro de la pila histórica del documento.", "Versión Duplicada", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }

        try {
            servicio.crearNuevaVersion(
                    codigo,
                    nuevaVersion,
                    txtNuevoTitulo.getText(),
                    txtNuevoContenido.getText(),
                    (String) cmbAutor.getSelectedItem()
            );
            txtNuevaVersion.setText("");
            
            int indiceActual = cmbDocumentos.getSelectedIndex();
                cargarSelectorDocumentos();
            if (indiceActual >= 0 && indiceActual < cmbDocumentos.getItemCount()) {
                cmbDocumentos.setSelectedIndex(indiceActual);
            }
            
            principal.actualizarResumen();
            JOptionPane.showMessageDialog(this, "Nueva versión registrada y versión anterior apilada correctamente.", "Versión Creada", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restaurarVersion() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un documento del listado.", "Dato Requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            VersionDocumento restaurada = servicio.restaurarVersionAnterior(
                    codigo,
                    (String) cmbResponsableRestauracion.getSelectedItem()
            );
            
            int indiceActual = cmbDocumentos.getSelectedIndex();
                cargarSelectorDocumentos();
                
            if (indiceActual >= 0 && indiceActual < cmbDocumentos.getItemCount()) {
                cmbDocumentos.setSelectedIndex(indiceActual);
            }
            
            principal.actualizarResumen();
            JOptionPane.showMessageDialog(this, "Se restauró la versión " + restaurada.getNumeroVersion() + " desde la cima de la pila y se registró evidencia en los comentarios.", "Restauración Exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Restaurar", JOptionPane.ERROR_MESSAGE);
        }
    }
}

