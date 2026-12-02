
package modelo;

import java.time.LocalDateTime;
import util.Catalogos;
import util.Validador;

public class SolicitudAprobacion {

    private String idSolicitud;
    private String codigoDocumento;
    private String tituloDocumento;
    private String prioridad;
    private int pesoPrioridad;
    private String solicitante;
    private LocalDateTime fechaSolicitud;
    private String estadoSolicitud;

    public SolicitudAprobacion(String idSolicitud, String codigoDocumento, String tituloDocumento, String prioridad, String solicitante, LocalDateTime fechaSolicitud) {
        this.idSolicitud = idSolicitud;
        this.codigoDocumento = codigoDocumento;
        this.tituloDocumento = tituloDocumento;
        this.prioridad = prioridad;
        this.pesoPrioridad = Catalogos.obtenerPesoPrioridad(prioridad);
        this.solicitante = solicitante;
        this.fechaSolicitud = fechaSolicitud;
        this.estadoSolicitud = "Pendiente";
    }

    public String getIdSolicitud() {
        return idSolicitud;
    }

    public String getCodigoDocumento() {
        return codigoDocumento;
    }

    public String getTituloDocumento() {
        return tituloDocumento;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public int getPesoPrioridad() {
        return pesoPrioridad;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public String getEstadoSolicitud() {
        return estadoSolicitud;
    }

    public void setEstadoSolicitud(String estadoSolicitud) {
        this.estadoSolicitud = estadoSolicitud;
    }

    @Override
    public String toString() {
        return idSolicitud + " | " + codigoDocumento + " | Prioridad: " + prioridad + " | " + Validador.formatearFecha(fechaSolicitud);
    }
}
