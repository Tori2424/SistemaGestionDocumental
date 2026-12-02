
package modelo;

import estructuras.ListaComentarios;
import estructuras.PilaVersiones;
import java.time.LocalDateTime;
import util.Validador;

public class Documento {

    private String codigo;
    private String titulo;
    private String area;
    private String tipo;
    private String responsable;
    private String versionActual;
    private String contenido;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaModificacion;
    private LocalDateTime fechaAprobacion;
    private PilaVersiones historialVersiones;
    private ListaComentarios comentarios;

    public Documento(String codigo, String titulo, String area, String tipo, String responsable, String versionInicial, String contenido, LocalDateTime fechaCreacion) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.area = area;
        this.tipo = tipo;
        this.responsable = responsable;
        this.versionActual = versionInicial;
        this.contenido = contenido;
        this.estado = "Borrador";
        this.fechaCreacion = fechaCreacion;
        this.fechaUltimaModificacion = fechaCreacion;
        this.fechaAprobacion = null;
        this.historialVersiones = new PilaVersiones();
        this.comentarios = new ListaComentarios();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getVersionActual() {
        return versionActual;
    }

    public void setVersionActual(String versionActual) {
        this.versionActual = versionActual;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaUltimaModificacion() {
        return fechaUltimaModificacion;
    }

    public void setFechaUltimaModificacion(LocalDateTime fechaUltimaModificacion) {
        this.fechaUltimaModificacion = fechaUltimaModificacion;
    }

    public LocalDateTime getFechaAprobacion() {
        return fechaAprobacion;
    }

    public void setFechaAprobacion(LocalDateTime fechaAprobacion) {
        this.fechaAprobacion = fechaAprobacion;
    }

    public PilaVersiones getHistorialVersiones() {
        return historialVersiones;
    }

    public ListaComentarios getComentarios() {
        return comentarios;
    }

    public void apilarVersionAnterior(VersionDocumento version) {
        historialVersiones.apilar(version);
    }

    public VersionDocumento restaurarVersionAnterior() {
        VersionDocumento restaurada = historialVersiones.desapilar();
        if (restaurada != null) {
            this.versionActual = restaurada.getNumeroVersion();
            this.titulo = restaurada.getTitulo();
            this.contenido = restaurada.getContenido();
            this.fechaUltimaModificacion = LocalDateTime.now();
        }
        return restaurada;
    }

    public void agregarComentario(ComentarioRevision comentario) {
        comentarios.agregar(comentario);
    }

    public boolean puedeVersionarseOEditarse() {
        return "Borrador".equals(estado) || "Observado".equals(estado);
    }

    public boolean esObsoleto() {
        return "Obsoleto".equals(estado);
    }

    
    @Override
    public String toString() {
        return codigo + " | " + titulo + " | " + versionActual + " | " + estado + " | Creado: " + Validador.formatearFecha(fechaCreacion);
    }
}
