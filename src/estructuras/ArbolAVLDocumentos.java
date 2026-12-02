
package estructuras;

import java.time.LocalDateTime;
import modelo.Documento;

public class ArbolAVLDocumentos {

    private static class NodoAVL {
        Documento documento;
        NodoAVL izquierdo;
        NodoAVL derecho;
        int altura;

        NodoAVL(Documento documento) {
            this.documento = documento;
            this.izquierdo = null;
            this.derecho = null;
            this.altura = 1;
        }
    }

    private NodoAVL raiz;
    private int tamanio;
    private StringBuilder historialRotaciones;

    public ArbolAVLDocumentos() {
        this.raiz = null;
        this.tamanio = 0;
        this.historialRotaciones = new StringBuilder();
    }

    private int altura(NodoAVL nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    private int obtenerFactorEquilibrio(NodoAVL nodo) {
        return nodo == null ? 0 : altura(nodo.izquierdo) - altura(nodo.derecho);
    }

    private void actualizarAltura(NodoAVL nodo) {
        nodo.altura = 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }

    private NodoAVL rotacionDerecha(NodoAVL y) {
        NodoAVL x = y.izquierdo;
        NodoAVL t2 = x.derecho;

        x.derecho = y;
        y.izquierdo = t2;

        actualizarAltura(y);
        actualizarAltura(x);

        return x;
    }

    private NodoAVL rotacionIzquierda(NodoAVL x) {
        NodoAVL y = x.derecho;
        NodoAVL t2 = y.izquierdo;

        y.izquierdo = x;
        x.derecho = t2;

        actualizarAltura(x);
        actualizarAltura(y);

        return y;
    }

    public void insertar(Documento documento) {
        if (documento == null) {
            throw new IllegalArgumentException("El documento no puede ser nulo.");
        }
        raiz = insertarRecursivo(raiz, documento);
        tamanio++;
    }

    private NodoAVL insertarRecursivo(NodoAVL nodo, Documento documento) {
        if (nodo == null) {
            return new NodoAVL(documento);
        }

        int comparacion = documento.getCodigo().compareToIgnoreCase(nodo.documento.getCodigo());

        if (comparacion < 0) {
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, documento);
        } else if (comparacion > 0) {
            nodo.derecho = insertarRecursivo(nodo.derecho, documento);
        } else {
            throw new IllegalArgumentException("Ya existe un documento registrado con el código " + documento.getCodigo() + ".");
        }

        actualizarAltura(nodo);
        int equilibrio = obtenerFactorEquilibrio(nodo);

        if (equilibrio > 1 && documento.getCodigo().compareToIgnoreCase(nodo.izquierdo.documento.getCodigo()) < 0) {
            historialRotaciones.append("Rotación Simple Derecha (LL) en nodo ")
                    .append(nodo.documento.getCodigo())
                    .append(" al insertar ")
                    .append(documento.getCodigo())
                    .append("\n");
            return rotacionDerecha(nodo);
        }

        if (equilibrio < -1 && documento.getCodigo().compareToIgnoreCase(nodo.derecho.documento.getCodigo()) > 0) {
            historialRotaciones.append("Rotación Simple Izquierda (RR) en nodo ")
                    .append(nodo.documento.getCodigo())
                    .append(" al insertar ")
                    .append(documento.getCodigo())
                    .append("\n");
            return rotacionIzquierda(nodo);
        }

        if (equilibrio > 1 && documento.getCodigo().compareToIgnoreCase(nodo.izquierdo.documento.getCodigo()) > 0) {
            historialRotaciones.append("Rotación Doble Izquierda-Derecha (LR) en nodo ")
                    .append(nodo.documento.getCodigo())
                    .append(" al insertar ")
                    .append(documento.getCodigo())
                    .append("\n");
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        if (equilibrio < -1 && documento.getCodigo().compareToIgnoreCase(nodo.derecho.documento.getCodigo()) < 0) {
            historialRotaciones.append("Rotación Doble Derecha-Izquierda (RL) en nodo ")
                    .append(nodo.documento.getCodigo())
                    .append(" al insertar ")
                    .append(documento.getCodigo())
                    .append("\n");
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    public Documento buscar(String codigo) {
        if (codigo == null) {
            return null;
        }
        NodoAVL actual = raiz;
        while (actual != null) {
            int comparacion = codigo.trim().compareToIgnoreCase(actual.documento.getCodigo());
            if (comparacion == 0) {
                return actual.documento;
            } else if (comparacion < 0) {
                actual = actual.izquierdo;
            } else {
                actual = actual.derecho;
            }
        }
        return null;
    }

    public boolean eliminarLogico(String codigo) {
        Documento doc = buscar(codigo);
        if (doc == null || doc.esObsoleto()) {
            return false;
        }
        doc.setEstado("Obsoleto");
        doc.setFechaUltimaModificacion(LocalDateTime.now());
        return true;
    }

    public int getTamanio() {
        return tamanio;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public Documento[] obtenerInorden() {
        Documento[] resultado = new Documento[tamanio];
        int[] indice = {0};
        llenarInorden(raiz, resultado, indice);
        return resultado;
    }

    private void llenarInorden(NodoAVL nodo, Documento[] arreglo, int[] indice) {
        if (nodo != null) {
            llenarInorden(nodo.izquierdo, arreglo, indice);
            arreglo[indice[0]++] = nodo.documento;
            llenarInorden(nodo.derecho, arreglo, indice);
        }
    }

    public String obtenerRecorridoInordenTexto() {
        StringBuilder sb = new StringBuilder();
        construirInordenTexto(raiz, sb);
        return sb.length() == 0 ? "Árbol AVL vacío." : sb.toString();
    }

    private void construirInordenTexto(NodoAVL nodo, StringBuilder sb) {
        if (nodo != null) {
            construirInordenTexto(nodo.izquierdo, sb);
            sb.append(formatearNodo(nodo)).append("\n");
            construirInordenTexto(nodo.derecho, sb);
        }
    }

    public String obtenerRecorridoPreordenTexto() {
        StringBuilder sb = new StringBuilder();
        construirPreordenTexto(raiz, sb);
        return sb.length() == 0 ? "Árbol AVL vacío." : sb.toString();
    }

    private void construirPreordenTexto(NodoAVL nodo, StringBuilder sb) {
        if (nodo != null) {
            sb.append(formatearNodo(nodo)).append("\n");
            construirPreordenTexto(nodo.izquierdo, sb);
            construirPreordenTexto(nodo.derecho, sb);
        }
    }

    public String obtenerRecorridoPostordenTexto() {
        StringBuilder sb = new StringBuilder();
        construirPostordenTexto(raiz, sb);
        return sb.length() == 0 ? "Árbol AVL vacío." : sb.toString();
    }

    private void construirPostordenTexto(NodoAVL nodo, StringBuilder sb) {
        if (nodo != null) {
            construirPostordenTexto(nodo.izquierdo, sb);
            construirPostordenTexto(nodo.derecho, sb);
            sb.append(formatearNodo(nodo)).append("\n");
        }
    }

    private String formatearNodo(NodoAVL nodo) {
        Documento d = nodo.documento;
        return d.getCodigo()
                + " | " + d.getTitulo()
                + " | Estado: " + d.getEstado()
                + " | Altura: " + nodo.altura
                + " | FE: " + obtenerFactorEquilibrio(nodo);
    }

    public String obtenerHistorialRotaciones() {
        if (historialRotaciones.length() == 0) {
            return "Aún no se han ejecutado rotaciones de balanceo.";
        }
        return historialRotaciones.toString();
    }

    public void limpiarHistorialRotaciones() {
        historialRotaciones.setLength(0);
    }
}
