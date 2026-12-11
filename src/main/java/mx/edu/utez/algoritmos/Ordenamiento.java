package mx.edu.utez.algoritmos;

import mx.edu.utez.modelo.TAD_CuentaUsuario;

public class Ordenamiento {

    public static void insercion(int[] arreglo) {
        for (int i = 1; i < arreglo.length; i++) {
            int actual = arreglo[i];
            int j = i - 1;
            while (j >= 0 && arreglo[j] > actual) {
                arreglo[j + 1] = arreglo[j];
                j--;
            }
            arreglo[j + 1] = actual;
        }
    }

    public static void insercionPorSaldo(TAD_CuentaUsuario[] cuentas) {
        for (int i = 1; i < cuentas.length; i++) {
            TAD_CuentaUsuario actual = cuentas[i];
            int j = i - 1;
            while (j >= 0 && cuentas[j].obtenerSaldo() < actual.obtenerSaldo()) {
                cuentas[j + 1] = cuentas[j];
                j--;
            }
            cuentas[j + 1] = actual;
        }
    }
}
