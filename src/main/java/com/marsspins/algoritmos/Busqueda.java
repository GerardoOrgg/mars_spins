package com.marsspins.algoritmos;

public final class Busqueda {

    private Busqueda() {}

    public static int binaria(int[] arreglo, int buscado) {
        int inicio = 0;
        int fin = arreglo.length - 1;
        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            if (arreglo[medio] == buscado) {
                return medio;
            }
            if (arreglo[medio] < buscado) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return -1;
    }
}
