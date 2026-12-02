
package estructuras;

import modelo.ComentarioRevision;

public class ListaComentarios {

    private static class NodoComentario {
        ComentarioRevision dato;
        NodoComentario siguiente;

        NodoComentario(ComentarioRevision dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private NodoComentario cabeza;
    private NodoComentario cola;
    private int tamanio;

    public ListaComentarios() {
        this.cabeza = null;
        this.cola = null;
        this.tamanio = 0;
    }

    public void agregar(ComentarioRevision comentario) {
        if (comentario == null) {
            return;
        }
        NodoComentario nuevo = new NodoComentario(comentario);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamanio++;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    public int getTamanio() {
        return tamanio;
    }

    public ComentarioRevision[] obtenerTodos() {
        ComentarioRevision[] arreglo = new ComentarioRevision[tamanio];
        NodoComentario actual = cabeza;
        int indice = 0;
        while (actual != null) {
            arreglo[indice++] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }

    public String obtenerResumenTexto() {
        if (estaVacia()) {
            return "Sin comentarios registrados.";
        }
        StringBuilder sb = new StringBuilder();
        NodoComentario actual = cabeza;
        int numero = 1;
        while (actual != null) {
            sb.append(numero++).append(". ").append(actual.dato.toString()).append("\n");
            actual = actual.siguiente;
        }
        return sb.toString();
    }
}

