
package servicio;


import estructuras.ArbolAVLDocumentos;
import estructuras.ColaAprobacion;
import java.time.LocalDateTime;
import modelo.ComentarioRevision;
import modelo.Documento;
import modelo.SolicitudAprobacion;
import modelo.VersionDocumento;
import util.Catalogos;
import util.Validador;

public class GestorDocumentalService {

    private final ArbolAVLDocumentos arbolDocumentos;
    private final ColaAprobacion colaAprobacion;
    private int contadorSolicitudes;

    public GestorDocumentalService() {
        this.arbolDocumentos = new ArbolAVLDocumentos();
        this.colaAprobacion = new ColaAprobacion();
        this.contadorSolicitudes = 1;
        cargarDatosIniciales();
    }

    public void registrarDocumento(String codigo, String titulo, String area, String tipo, String responsable, String versionInicial, String contenido) {
        String codigoNormalizado = normalizarCodigo(codigo);
        if (!Validador.esCodigoValido(codigoNormalizado)) {
            throw new IllegalArgumentException("El código es obligatorio y debe cumplir el formato DOC-0001.");
        }
        if (arbolDocumentos.buscar(codigoNormalizado) != null) {
            throw new IllegalArgumentException("Ya existe un documento registrado con el código " + codigoNormalizado + ".");
        }
        validarMetadatosDocumento(titulo, area, tipo, responsable, versionInicial, contenido);

        Documento nuevo = new Documento(
                codigoNormalizado,
                titulo.trim(),
                area,
                tipo,
                responsable,
                versionInicial.trim(),
                contenido.trim(),
                LocalDateTime.now()
        );
        nuevo.agregarComentario(new ComentarioRevision(
                responsable,
                "Registro",
                "Documento creado en estado Borrador con versión inicial " + versionInicial.trim() + ".",
                LocalDateTime.now()
        ));
        arbolDocumentos.insertar(nuevo);
    }

    public void actualizarDocumento(String codigo, String nuevoTitulo, String nuevaArea, String nuevoTipo, String nuevoResponsable, String nuevoContenido) {
        Documento doc = obtenerDocumentoExistente(codigo);
        if (!doc.puedeVersionarseOEditarse()) {
            throw new IllegalStateException("Solo se pueden editar documentos en estado Borrador u Observado. Estado actual: " + doc.getEstado() + ".");
        }
        validarMetadatosDocumento(nuevoTitulo, nuevaArea, nuevoTipo, nuevoResponsable, doc.getVersionActual(), nuevoContenido);

        doc.setTitulo(nuevoTitulo.trim());
        doc.setArea(nuevaArea);
        doc.setTipo(nuevoTipo);
        doc.setResponsable(nuevoResponsable);
        doc.setContenido(nuevoContenido.trim());
        doc.setFechaUltimaModificacion(LocalDateTime.now());
        doc.agregarComentario(new ComentarioRevision(
                nuevoResponsable,
                "Actualización",
                "Metadatos y contenido del documento actualizados correctamente.",
                LocalDateTime.now()
        ));
    }

    public void crearNuevaVersion(String codigo, String nuevaVersion, String nuevoTitulo, String nuevoContenido, String autor) {
        Documento doc = obtenerDocumentoExistente(codigo);
        if (doc.esObsoleto() || "En Revisión".equals(doc.getEstado())) {
            throw new IllegalStateException("No se puede crear una nueva versión mientras el documento esté en estado " + doc.getEstado() + ".");
        }
        if (!Validador.esVersionValida(nuevaVersion)) {
            throw new IllegalArgumentException("La nueva versión debe cumplir el formato v1.0, v1.1 o v2.0.");
        }
        String versionLimpia = nuevaVersion.trim();
        if (versionLimpia.equalsIgnoreCase(doc.getVersionActual())) {
            throw new IllegalArgumentException("La nueva versión debe ser distinta a la versión actual (" + doc.getVersionActual() + ").");
        }
        if (!Validador.esTituloValido(nuevoTitulo)) {
            throw new IllegalArgumentException("El título es obligatorio y debe tener entre 5 y 120 caracteres.");
        }
        if (!Validador.esTextoValido(nuevoContenido)) {
            throw new IllegalArgumentException("El contenido descriptivo no puede estar vacío al crear una nueva versión.");
        }
        if (!Catalogos.existeEnCatalogo(autor, Catalogos.RESPONSABLES)) {
            throw new IllegalArgumentException("Debe seleccionar un autor válido desde el catálogo.");
        }

        VersionDocumento versionAnterior = new VersionDocumento(
                doc.getVersionActual(),
                doc.getTitulo(),
                doc.getContenido(),
                doc.getResponsable(),
                doc.getFechaUltimaModificacion()
        );
        doc.apilarVersionAnterior(versionAnterior);

        String estadoPrevio = doc.getEstado();
        doc.setVersionActual(versionLimpia);
        doc.setTitulo(nuevoTitulo.trim());
        doc.setContenido(nuevoContenido.trim());
        doc.setResponsable(autor);
        doc.setFechaUltimaModificacion(LocalDateTime.now());

        if ("Publicado".equals(estadoPrevio)) {
            doc.setEstado("Borrador");
            doc.agregarComentario(new ComentarioRevision(
                    autor,
                    "Nueva Versión",
                    "Se creó versión de trabajo " + versionLimpia + " desde Publicado (versión " + versionAnterior.getNumeroVersion() + " apilada). Estado cambiado a Borrador.",
                    LocalDateTime.now()
            ));
        } else {
            doc.agregarComentario(new ComentarioRevision(
                    autor,
                    "Nueva Versión",
                    "Se registró la versión " + versionLimpia + " y se apiló la versión previa " + versionAnterior.getNumeroVersion() + ".",
                    LocalDateTime.now()
            ));
        }
    }

    public VersionDocumento restaurarVersionAnterior(String codigo, String responsableAccion) {
        Documento doc = obtenerDocumentoExistente(codigo);
        if (!doc.puedeVersionarseOEditarse()) {
            throw new IllegalStateException("Solo se puede restaurar versiones si el documento está en Borrador u Observado. Estado actual: " + doc.getEstado() + ".");
        }
        if (doc.getHistorialVersiones().estaVacia()) {
            throw new IllegalStateException("No se puede restaurar porque la pila de versiones del documento está vacía.");
        }
        if (!Catalogos.existeEnCatalogo(responsableAccion, Catalogos.RESPONSABLES)) {
            throw new IllegalArgumentException("Debe seleccionar un responsable válido para registrar la restauración.");
        }

        String versionDescartada = doc.getVersionActual();
        VersionDocumento restaurada = doc.restaurarVersionAnterior();

        doc.agregarComentario(new ComentarioRevision(
                responsableAccion,
                "Restauración",
                "Se restauró la versión " + restaurada.getNumeroVersion() + " desde la pila, reemplazando la versión " + versionDescartada + ".",
                LocalDateTime.now()
        ));
        return restaurada;
    }

    public SolicitudAprobacion enviarAAprobacion(String codigo, String prioridad, String solicitante) {
        Documento doc = obtenerDocumentoExistente(codigo);
        if (doc.esObsoleto()) {
            throw new IllegalStateException("No se puede enviar a aprobación un documento Obsoleto.");
        }
        if ("Publicado".equals(doc.getEstado())) {
            throw new IllegalStateException("El documento ya está Publicado. Cree una nueva versión de trabajo antes de enviarlo nuevamente.");
        }
        if ("En Revisión".equals(doc.getEstado()) || colaAprobacion.existeSolicitudPendiente(doc.getCodigo())) {
            throw new IllegalStateException("El documento " + doc.getCodigo() + " ya tiene una solicitud pendiente en cola.");
        }
        if (!Catalogos.existeEnCatalogo(prioridad, Catalogos.PRIORIDADES)) {
            throw new IllegalArgumentException("Seleccione una prioridad válida desde el catálogo.");
        }
        if (!Catalogos.existeEnCatalogo(solicitante, Catalogos.RESPONSABLES)) {
            throw new IllegalArgumentException("Seleccione un solicitante válido desde el catálogo.");
        }

        
        String idSolicitud = String.format("SOL-%04d", contadorSolicitudes++);
        LocalDateTime ahora = LocalDateTime.now();
        SolicitudAprobacion solicitud = new SolicitudAprobacion(
                idSolicitud,
                doc.getCodigo(),
                doc.getTitulo(),
                prioridad,
                solicitante,
                ahora
        );

        colaAprobacion.encolar(solicitud);
        doc.setEstado("En Revisión");
        doc.setFechaUltimaModificacion(ahora);
        doc.agregarComentario(new ComentarioRevision(
                solicitante,
                "Envío a Aprobación",
                "Solicitud " + idSolicitud + " encolada con prioridad " + prioridad + ".",
                ahora
        ));
        return solicitud;
    }

    public SolicitudAprobacion atenderSiguienteSolicitud(boolean aprobar, String revisor, String comentario, LocalDateTime fechaAtencion) {
        if (colaAprobacion.estaVacia()) {
            throw new IllegalStateException("No existen solicitudes pendientes en la cola de aprobación.");
        }
        if (!Catalogos.existeEnCatalogo(revisor, Catalogos.RESPONSABLES)) {
            throw new IllegalArgumentException("Debe seleccionar un revisor válido desde el catálogo.");
        }
        if (!aprobar && !Validador.esComentarioValido(comentario)) {
            throw new IllegalArgumentException("Para observar un documento debe ingresar un comentario de al menos 15 caracteres.");
        }

        SolicitudAprobacion siguiente = colaAprobacion.verFrente();
        Documento doc = obtenerDocumentoExistente(siguiente.getCodigoDocumento());
        LocalDateTime fechaEvaluada = (fechaAtencion != null) ? fechaAtencion : LocalDateTime.now();

        if (!Validador.esFechaAprobacionValida(doc.getFechaCreacion(), fechaEvaluada)) {
            throw new IllegalArgumentException("La fecha de aprobación no puede ser anterior a la fecha de creación del documento.");
        }

        SolicitudAprobacion atendida = colaAprobacion.desencolar();
        doc.setFechaUltimaModificacion(fechaEvaluada);

        if (aprobar) {
            atendida.setEstadoSolicitud("Aprobada");
            doc.setEstado("Publicado");
            doc.setFechaAprobacion(fechaEvaluada);
            String detalle = Validador.esTextoValido(comentario)
                    ? comentario.trim()
                    : "Documento aprobado y publicado tras revisión conforme.";
            doc.agregarComentario(new ComentarioRevision(
                    revisor,
                    "Aprobación",
                    "Solicitud " + atendida.getIdSolicitud() + " aprobada: " + detalle,
                    fechaEvaluada
            ));
        } else {
            atendida.setEstadoSolicitud("Observada");
            doc.setEstado("Observado");
            doc.agregarComentario(new ComentarioRevision(
                    revisor,
                    "Observación",
                    "Solicitud " + atendida.getIdSolicitud() + " observada: " + comentario.trim(),
                    fechaEvaluada
            ));
        }
        return atendida;
    }

    public void registrarComentario(String codigo, String revisor, String tipo, String comentario) {
        Documento doc = obtenerDocumentoExistente(codigo);
        if (doc.esObsoleto()) {
            throw new IllegalStateException("No se pueden agregar comentarios a un documento Obsoleto.");
        }
        if (!Catalogos.existeEnCatalogo(revisor, Catalogos.RESPONSABLES)) {
            throw new IllegalArgumentException("Debe seleccionar un revisor válido desde el catálogo.");
        }
        if (!Validador.esComentarioValido(comentario)) {
            throw new IllegalArgumentException("El comentario debe tener al menos 15 caracteres.");
        }
        String tipoLimpio = Validador.esTextoValido(tipo) ? tipo.trim() : "Observación";
        doc.agregarComentario(new ComentarioRevision(
                revisor,
                tipoLimpio,
                comentario.trim(),
                LocalDateTime.now()
        ));
    }

    public void eliminarDocumentoLogico(String codigo, String responsable, String motivo) {
        Documento doc = obtenerDocumentoExistente(codigo);
        if (doc.esObsoleto()) {
            throw new IllegalStateException("El documento " + doc.getCodigo() + " ya se encuentra en estado Obsoleto.");
        }
        if (!Catalogos.existeEnCatalogo(responsable, Catalogos.RESPONSABLES)) {
            throw new IllegalArgumentException("Debe seleccionar un responsable válido desde el catálogo.");
        }

        arbolDocumentos.eliminarLogico(doc.getCodigo());
        colaAprobacion.eliminarPorCodigoDocumento(doc.getCodigo());

        String textoMotivo = Validador.esComentarioValido(motivo)
                ? motivo.trim()
                : "Documento dado de baja lógica conservando su historial de versiones.";
        doc.agregarComentario(new ComentarioRevision(
                responsable,
                "Baja Lógica",
                textoMotivo,
                LocalDateTime.now()
        ));
    }

    public Documento buscarDocumentoPorCodigo(String codigo) {
        String codigoNormalizado = normalizarCodigo(codigo);
        if (!Validador.esCodigoValido(codigoNormalizado)) {
            throw new IllegalArgumentException("Ingrese un código válido con formato DOC-0001.");
        }
        return arbolDocumentos.buscar(codigoNormalizado);
    }

    public Documento[] obtenerTodosOrdenadosPorCodigo() {
        return arbolDocumentos.obtenerInorden();
    }

    public Documento[] filtrarDocumentos(String area, String tipo, String estado, String responsable) {
        Documento[] todos = arbolDocumentos.obtenerInorden();
        int coincidencias = 0;

        for (Documento doc : todos) {
            if (cumpleFiltros(doc, area, tipo, estado, responsable)) {
                coincidencias++;
            }
        }

        Documento[] filtrados = new Documento[coincidencias];
        int indice = 0;
        for (Documento doc : todos) {
            if (cumpleFiltros(doc, area, tipo, estado, responsable)) {
                filtrados[indice++] = doc;
            }
        }
        return filtrados;
    }

    private boolean cumpleFiltros(Documento doc, String area, String tipo, String estado, String responsable) {
        boolean okArea = area == null || "Todos".equalsIgnoreCase(area) || doc.getArea().equalsIgnoreCase(area);
        boolean okTipo = tipo == null || "Todos".equalsIgnoreCase(tipo) || doc.getTipo().equalsIgnoreCase(tipo);
        boolean okEstado = estado == null || "Todos".equalsIgnoreCase(estado) || doc.getEstado().equalsIgnoreCase(estado);
        boolean okResponsable = responsable == null || "Todos".equalsIgnoreCase(responsable) || doc.getResponsable().equalsIgnoreCase(responsable);
        return okArea && okTipo && okEstado && okResponsable;
    }

    public SolicitudAprobacion[] obtenerSolicitudesPendientes() {
        return colaAprobacion.obtenerPendientes();
    }

    public SolicitudAprobacion verSiguienteSolicitud() {
        return colaAprobacion.verFrente();
    }

    public int getTotalDocumentos() {
        return arbolDocumentos.getTamanio();
    }

    public int getTotalSolicitudesPendientes() {
        return colaAprobacion.getTamanio();
    }

    public String obtenerRecorridoInorden() {
        return arbolDocumentos.obtenerRecorridoInordenTexto();
    }

    public String obtenerRecorridoPreorden() {
        return arbolDocumentos.obtenerRecorridoPreordenTexto();
    }

    public String obtenerRecorridoPostorden() {
        return arbolDocumentos.obtenerRecorridoPostordenTexto();
    }

    public String obtenerHistorialRotacionesAVL() {
        return arbolDocumentos.obtenerHistorialRotaciones();
    }

    public void limpiarHistorialRotacionesAVL() {
        arbolDocumentos.limpiarHistorialRotaciones();
    }

    private Documento obtenerDocumentoExistente(String codigo) {
        Documento doc = buscarDocumentoPorCodigo(codigo);
        if (doc == null) {
            throw new IllegalArgumentException("No se encontró ningún documento con el código " + normalizarCodigo(codigo) + ".");
        }
        return doc;
    }

    private String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }

    
    private void validarMetadatosDocumento(String titulo, String area, String tipo, String responsable, String version, String contenido) {
        if (!Validador.esTituloValido(titulo)) {
            throw new IllegalArgumentException("El título es obligatorio y debe tener entre 5 y 120 caracteres.");
        }
        if (!Catalogos.existeEnCatalogo(area, Catalogos.AREAS)) {
            throw new IllegalArgumentException("Debe seleccionar un área válida desde el catálogo.");
        }
        if (!Catalogos.existeEnCatalogo(tipo, Catalogos.TIPOS_DOCUMENTO)) {
            throw new IllegalArgumentException("Debe seleccionar un tipo documental válido desde el catálogo.");
        }
        if (!Catalogos.existeEnCatalogo(responsable, Catalogos.RESPONSABLES)) {
            throw new IllegalArgumentException("Debe seleccionar un responsable válido desde el catálogo.");
        }
        if (!Validador.esVersionValida(version)) {
            throw new IllegalArgumentException("La versión debe cumplir el formato v1.0, v1.1 o v2.0.");
        }
        if (!Validador.esTextoValido(contenido)) {
            throw new IllegalArgumentException("El contenido descriptivo del documento es obligatorio.");
        }
    }

    private void cargarDatosIniciales() {
        registrarDocumento("DOC-0030", "Contrato Marco de Servicios TI", "Legal", "Contrato", "Ana Torres", "v1.0", "Cláusulas generales de prestación de servicios tecnológicos y soporte.");
        crearNuevaVersion("DOC-0030", "v1.1", "Contrato Marco de Servicios TI", "Cláusulas actualizadas con niveles de servicio SLA y penalidades.", "Ana Torres");
        enviarAAprobacion("DOC-0030", "Alta", "Ana Torres");
        atenderSiguienteSolicitud(true, "Carlos Mendoza", "Cláusulas revisadas y conformes con el área legal.", LocalDateTime.now().plusMinutes(1));

        registrarDocumento("DOC-0020", "Informe Trimestral de Auditoría Interna", "Finanzas", "Informe", "Carlos Mendoza", "v1.0", "Resultados preliminares de control presupuestal del primer trimestre.");
        crearNuevaVersion("DOC-0020", "v1.1", "Informe Trimestral de Auditoría Interna", "Se incorporan cuadros comparativos de ejecución presupuestal.", "Carlos Mendoza");
        enviarAAprobacion("DOC-0020", "Media", "Carlos Mendoza");
        atenderSiguienteSolicitud(false, "Elena Ríos", "Falta detallar las observaciones del centro de costos operativo.", LocalDateTime.now().plusMinutes(1));

        registrarDocumento("DOC-0010", "Acta de Comité Directivo Mensual", "Gerencia", "Acta", "Elena Ríos", "v1.0", "Acuerdos principales sobre expansión de cartera de clientes corporativos.");
        enviarAAprobacion("DOC-0010", "Alta", "Elena Ríos");

        registrarDocumento("DOC-0040", "Procedimiento de Gestión de Incidentes", "Sistemas", "Procedimiento", "Jorge Salazar", "v1.0", "Flujo estándar de atención, escalamiento y cierre de tickets críticos.");
        crearNuevaVersion("DOC-0040", "v1.1", "Procedimiento de Gestión de Incidentes", "Se añade matriz de tiempos de respuesta según severidad.", "Jorge Salazar");
        crearNuevaVersion("DOC-0040", "v2.0", "Procedimiento de Gestión de Incidentes", "Versión integral alineada a buenas prácticas ITIL.", "Jorge Salazar");
        enviarAAprobacion("DOC-0040", "Baja", "Jorge Salazar");

        registrarDocumento("DOC-0050", "Política de Seguridad de la Información", "Sistemas", "Política", "Lucía Paredes", "v1.0", "Lineamientos obligatorios de control de accesos y respaldo de datos.");
        enviarAAprobacion("DOC-0050", "Alta", "Lucía Paredes");

        registrarDocumento("DOC-0025", "Informe de Evaluación de Desempeño", "Recursos Humanos", "Informe", "Lucía Paredes", "v1.0", "Indicadores semestrales de productividad por equipo de consultoría.");

        registrarDocumento("DOC-0005", "Procedimiento de Compras Menores", "Operaciones", "Procedimiento", "Jorge Salazar", "v1.0", "Guía rápida para adquisiciones operativas menores a tres UIT.");
        eliminarDocumentoLogico("DOC-0005", "Elena Ríos", "Reemplazado por el nuevo reglamento general de adquisiciones.");

        registrarDocumento("DOC-0008", "Política de Trabajo Híbrido", "Recursos Humanos", "Política", "Ana Torres", "v1.0", "Condiciones de asistencia presencial y trabajo remoto para consultores.");
    }
}

