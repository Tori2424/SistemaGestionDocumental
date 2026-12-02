

package estructuras;

import modelo.SolicitudAprobacion;

public class ColaAprobacion {

    private static class NodoSolicitud {
        SolicitudAprobacion dato;
        NodoSolicitud siguiente;

        NodoSolicitud(SolicitudAprobacion dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private NodoSolicitud frente;
    private int tamanio;

    public ColaAprobacion() {
        this.frente = null;
        this.tamanio = 0;
    }

    public void encolar(SolicitudAprobacion solicitud) {
        if (solicitud == null) {
            return;
        }
        NodoSolicitud nuevo = new NodoSolicitud(solicitud);
        if (frente == null || debeIrAntes(solicitud, frente.dato)) {
            nuevo.siguiente = frente;
            frente = nuevo;
        } else {
            NodoSolicitud actual = frente;
            while (actual.siguiente != null && !debeIrAntes(solicitud, actual.siguiente.dato)) {
                actual = actual.siguiente;
            }
            nuevo.siguiente = actual.siguiente;
            actual.siguiente = nuevo;
        }
        tamanio++;
    }

    private boolean debeIrAntes(SolicitudAprobacion nueva, SolicitudAprobacion existente) {
        if (nueva.getPesoPrioridad() != existente.getPesoPrioridad()) {
            return nueva.getPesoPrioridad() < existente.getPesoPrioridad();
        }
        return nueva.getFechaSolicitud().isBefore(existente.getFechaSolicitud());
    }

    public SolicitudAprobacion desencolar() {
        if (estaVacia()) {
            return null;
        }
        SolicitudAprobacion atendida = frente.dato;
        frente = frente.siguiente;
        tamanio--;
        return atendida;
    }

    public SolicitudAprobacion verFrente() {
        if (estaVacia()) {
            return null;
        }
        return frente.dato;
    }

    public boolean existeSolicitudPendiente(String codigoDocumento) {
        NodoSolicitud actual = frente;
        while (actual != null) {
            if (actual.dato.getCodigoDocumento().equalsIgnoreCase(codigoDocumento)) {
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public boolean eliminarPorCodigoDocumento(String codigoDocumento) {
        if (estaVacia()) {
            return false;
        }
        if (frente.dato.getCodigoDocumento().equalsIgnoreCase(codigoDocumento)) {
            frente = frente.siguiente;
            tamanio--;
            return true;
        }
        NodoSolicitud actual = frente;
        while (actual.siguiente != null) {
            if (actual.siguiente.dato.getCodigoDocumento().equalsIgnoreCase(codigoDocumento)) {
                actual.siguiente = actual.siguiente.siguiente;
                tamanio--;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int getTamanio() {
        return tamanio;
    }

    public SolicitudAprobacion[] obtenerPendientes() {
        SolicitudAprobacion[] arreglo = new SolicitudAprobacion[tamanio];
        NodoSolicitud actual = frente;
        int indice = 0;
        while (actual != null) {
            arreglo[indice++] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }
}
