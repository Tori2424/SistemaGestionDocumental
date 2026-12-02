package modelo;

import java.time.LocalDateTime;
import util.Validador;

public class ComentarioRevision {

    private String revisor;
    private String tipo;
    private String comentario;
    private LocalDateTime fecha;

    public ComentarioRevision(String revisor, String tipo, String comentario, LocalDateTime fecha) {
        this.revisor = revisor;
        this.tipo = tipo;
        this.comentario = comentario;
        this.fecha = fecha;
    }

    public String getRevisor() {
        return revisor;
    }

    public String getTipo() {
        return tipo;
    }

    public String getComentario() {
        return comentario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return "[" + Validador.formatearFecha(fecha) + "] " + tipo + " - " + revisor + ": " + comentario;
    }
}
