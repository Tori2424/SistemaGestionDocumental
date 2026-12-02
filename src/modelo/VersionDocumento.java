package modelo;

import java.time.LocalDateTime;
import util.Validador;

public class VersionDocumento {

    private String numeroVersion;
    private String titulo;
    private String contenido;
    private String autor;
    private LocalDateTime fechaCreacion;

    public VersionDocumento(String numeroVersion, String titulo, String contenido, String autor, LocalDateTime fechaCreacion) {
        this.numeroVersion = numeroVersion;
        this.titulo = titulo;
        this.contenido = contenido;
        this.autor = autor;
        this.fechaCreacion = fechaCreacion;
    }

    public String getNumeroVersion() {
        return numeroVersion;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public String getAutor() {
        return autor;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    @Override
    public String toString() {
        return numeroVersion + " - " + titulo + " (" + Validador.formatearFecha(fechaCreacion) + ")";
    }
}
