package estructuras;

import modelo.VersionDocumento;

public class PilaVersiones {

    private static class NodoVersion {
        VersionDocumento dato;
        NodoVersion siguiente;

        NodoVersion(VersionDocumento dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private NodoVersion cima;
    private int tamanio;

    public PilaVersiones() {
        this.cima = null;
        this.tamanio = 0;
    }

    public void apilar(VersionDocumento version) {
        if (version == null) {
            return;
        }
        NodoVersion nuevo = new NodoVersion(version);
        nuevo.siguiente = cima;
        cima = nuevo;
        tamanio++;
    }

    public VersionDocumento desapilar() {
        if (estaVacia()) {
            return null;
        }
        VersionDocumento dato = cima.dato;
        cima = cima.siguiente;
        tamanio--;
        return dato;
    }

    public VersionDocumento verCima() {
        if (estaVacia()) {
            return null;
        }
        return cima.dato;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int getTamanio() {
        return tamanio;
    }

    public VersionDocumento[] obtenerHistorial() {
        VersionDocumento[] arreglo = new VersionDocumento[tamanio];
        NodoVersion actual = cima;
        int indice = 0;
        while (actual != null) {
            arreglo[indice++] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }
}


