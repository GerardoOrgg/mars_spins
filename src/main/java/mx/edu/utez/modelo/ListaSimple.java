package mx.edu.utez.modelo;

public class ListaSimple {

    private Nodo inicio;

    public ListaSimple() {
        inicio = null;
    }

    public void insertarInicio(String nuevoDato) {
        Nodo nuevo = new Nodo(nuevoDato);
        nuevo.siguiente = inicio;
        inicio = nuevo;
    }

    public void insertarFinal(String datoNuevo) {
        Nodo ultimo = new Nodo(datoNuevo);
        if (inicio == null) {
            inicio = ultimo;
        } else {
            Nodo actual = inicio;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = ultimo;
        }
    }

    public void eliminarUltimo() {
        if (inicio == null) {
            return;
        }
        if (inicio.siguiente == null) {
            inicio = null;
            return;
        }
        Nodo actual = inicio;
        while (actual.siguiente.siguiente != null) {
            actual = actual.siguiente;
        }
        actual.siguiente = null;
    }

    public int contar() {
        int total = 0;
        Nodo actual = inicio;
        while (actual != null) {
            total++;
            actual = actual.siguiente;
        }
        return total;
    }

    public String[] mostrar() {
        String[] datos = new String[contar()];
        Nodo actual = inicio;
        int i = 0;
        while (actual != null) {
            datos[i] = actual.dato;
            i++;
            actual = actual.siguiente;
        }
        return datos;
    }
}
