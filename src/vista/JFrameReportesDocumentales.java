
package vista;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import modelo.Documento;
import servicio.GestorDocumentalService;
import util.Catalogos;
import util.Validador;

public class JFrameReportesDocumentales extends JFrame {

    private final GestorDocumentalService servicio;
    private final JFramePrincipal principal;

    private JComboBox<String> cmbFiltroArea;
    private JComboBox<String> cmbFiltroTipo;
    private JComboBox<String> cmbFiltroEstado;
    private JComboBox<String> cmbFiltroResponsable;
    private JTable tablaReportes;
    private DefaultTableModel modeloTabla;
    private JLabel lblResumenFiltro;

    public JFrameReportesDocumentales(GestorDocumentalService servicio, JFramePrincipal principal) {
        this.servicio = servicio;
        this.principal = principal;
        inicializarComponentes();
        aplicarFiltros();
    }

    private void inicializarComponentes() {
        setTitle("Módulo de Reportes Documentales - Consultas y Consolidado por Área y Estado");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1140, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de Reporte (Sobre Recorrido Inorden del AVL)"));

        cmbFiltroArea = crearComboConTodos(Catalogos.AREAS);
        cmbFiltroTipo = crearComboConTodos(Catalogos.TIPOS_DOCUMENTO);
        cmbFiltroEstado = crearComboConTodos(Catalogos.ESTADOS_DOCUMENTO);
        cmbFiltroResponsable = crearComboConTodos(Catalogos.RESPONSABLES);

        JButton btnFiltrar = new JButton("Aplicar Filtros");
        JButton btnLimpiar = new JButton("Mostrar Todos");

        btnFiltrar.addActionListener(e -> aplicarFiltros());
        
        btnLimpiar.addActionListener(e -> {
            cmbFiltroArea.setSelectedIndex(0);
            cmbFiltroTipo.setSelectedIndex(0);
            cmbFiltroEstado.setSelectedIndex(0);
            cmbFiltroResponsable.setSelectedIndex(0);
            aplicarFiltros();
        });

        panelFiltros.add(new JLabel("Área:"));
        panelFiltros.add(cmbFiltroArea);
        panelFiltros.add(new JLabel("Tipo:"));
        panelFiltros.add(cmbFiltroTipo);
        panelFiltros.add(new JLabel("Estado:"));
        panelFiltros.add(cmbFiltroEstado);
        panelFiltros.add(new JLabel("Responsable:"));
        panelFiltros.add(cmbFiltroResponsable);
        panelFiltros.add(btnFiltrar);
        panelFiltros.add(btnLimpiar);

        add(panelFiltros, BorderLayout.NORTH);

        JPanel panelTabla = new JPanel(new BorderLayout(6, 6));
        panelTabla.setBorder(BorderFactory.createTitledBorder("Listado Consolidado de Documentos"));

        String[] columnas = {
            "Código", "Título", "Área", "Tipo", "Responsable",
            "Versión", "Estado", "Pila Ver.", "Comentarios", "Creación", "Aprobación"
        };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaReportes = new JTable(modeloTabla);
        tablaReportes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaReportes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaReportes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        panelTabla.add(new JScrollPane(tablaReportes), BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new GridLayout(2, 1, 4, 4));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));

        lblResumenFiltro = new JLabel("Resumen: -", SwingConstants.LEFT);
        lblResumenFiltro.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel panelBotonVolver = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVolver = new JButton("Volver al Menú Principal");
        btnVolver.addActionListener(e -> {
            principal.actualizarResumen();
            dispose();
        });
        panelBotonVolver.add(btnVolver);

        panelInferior.add(lblResumenFiltro);
        panelInferior.add(panelBotonVolver);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JComboBox<String> crearComboConTodos(String[] elementos) {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem("Todos");
        
        for (String item : elementos) {
            combo.addItem(item);
        }
        return combo;
    }

    private void aplicarFiltros() {
        String area = (String) cmbFiltroArea.getSelectedItem();
        String tipo = (String) cmbFiltroTipo.getSelectedItem();
        String estado = (String) cmbFiltroEstado.getSelectedItem();
        String responsable = (String) cmbFiltroResponsable.getSelectedItem();

        Documento[] resultados = servicio.filtrarDocumentos(area, tipo, estado, responsable);
        modeloTabla.setRowCount(0);

        int borradores = 0;
        int enRevision = 0;
        int observados = 0;
        int publicados = 0;
        int obsoletos = 0;

        for (Documento doc : resultados) {
            switch (doc.getEstado()) {
                case "Borrador" -> borradores++;
                case "En Revisión" -> enRevision++;
                case "Observado" -> observados++;
                case "Publicado" -> publicados++;
                case "Obsoleto" -> obsoletos++;
                default -> {
                }
            }
            modeloTabla.addRow(new Object[]{
                doc.getCodigo(),
                doc.getTitulo(),
                doc.getArea(),
                doc.getTipo(),
                doc.getResponsable(),
                doc.getVersionActual(),
                doc.getEstado(),
                doc.getHistorialVersiones().getTamanio(),
                doc.getComentarios().getTamanio(),
                Validador.formatearFecha(doc.getFechaCreacion()),
                Validador.formatearFecha(doc.getFechaAprobacion())
            });
        }

        lblResumenFiltro.setText(String.format(
                "Total mostrados: %d   |   Publicados: %d   |   Observados: %d   |   En Revisión: %d   |   Borradores: %d   |   Obsoletos: %d",
                resultados.length, publicados, observados, enRevision, borradores, obsoletos
        ));
    }
}

