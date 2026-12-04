package com.marsspins.servicio;

import com.marsspins.algoritmos.Busqueda;
import com.marsspins.algoritmos.Ordenamiento;
import com.marsspins.dto.ResultadoRuleta;
import com.marsspins.modelo.ListaEnlazada;
import com.marsspins.modelo.TAD_CuentaUsuario;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class RuletaService {
    public static final int TAMANIO_HISTORIAL = 10;
    public static final double PAGO_NUMERO = 36;
    public static final double PAGO_COLOR = 2;

    private final String[] ruleta = new String[37];
    private final ListaEnlazada historial = new ListaEnlazada();
    private final Random rnd = new Random();

    public RuletaService() {
        inicializarRuleta();
    }

    private void inicializarRuleta() {
        int[] rojos = {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36};
        ruleta[0] = "0 - Verde";
        for (int i = 1; i <= 36; i++) {
            boolean esRojo = false;
            for (int r : rojos) {
                if (r == i) {
                    esRojo = true;
                    break;
                }
            }
            ruleta[i] = i + (esRojo ? " - Rojo" : " - Negro");
        }
    }

    public String getCasilla(int indice) {
        return ruleta[indice];
    }

    public String[] getCasillas() {
        return ruleta.clone();
    }

    public synchronized List<String> getHistorial() {
        return historial.aLista();
    }

    public static String colorDe(String casilla) {
        return casilla.substring(casilla.indexOf('-') + 1).trim().toLowerCase();
    }

    public synchronized ResultadoRuleta girar(TAD_CuentaUsuario cuenta, String colorApuesta,
                                              List<Integer> numerosApuesta, Double monto) {
        String color = colorApuesta == null ? "" : colorApuesta.trim().toLowerCase();
        if (!color.isEmpty() && !color.equals("rojo") && !color.equals("negro")) {
            throw new MarsSpinsException("Color no valido. Debe ser 'rojo' o 'negro'.");
        }
        if (monto == null || monto <= 0) {
            throw new MarsSpinsException("Elige una ficha para apostar");
        }

        int[] numeros = convertirNumeros(numerosApuesta);
        int cantidadApuestas = numeros.length + (color.isEmpty() ? 0 : 1);
        if (cantidadApuestas == 0) {
            throw new MarsSpinsException("Elige un color o al menos un numero");
        }

        double total = monto * cantidadApuestas;
        if (!cuenta.realizarApuesta(total)) {
            throw new MarsSpinsException("Saldo insuficiente");
        }

        Ordenamiento.insercion(numeros);

        int indiceGanador = rnd.nextInt(37);
        String casillaGanadora = ruleta[indiceGanador];

        int posicion = Busqueda.binaria(numeros, indiceGanador);
        boolean acertoColor = !color.isEmpty() && colorDe(casillaGanadora).equals(color);

        double ganancia = 0;
        if (posicion >= 0) {
            ganancia += monto * PAGO_NUMERO;
        }
        if (acertoColor) {
            ganancia += monto * PAGO_COLOR;
        }
        if (ganancia > 0) {
            cuenta.registrarResultado(ganancia);
        }

        historial.insertarAlInicio(casillaGanadora);
        if (historial.getTamanio() > TAMANIO_HISTORIAL) {
            historial.eliminarUltimo();
        }

        return new ResultadoRuleta(indiceGanador, casillaGanadora, colorDe(casillaGanadora),
                ganancia > 0, total, ganancia, cuenta.obtenerSaldo(),
                numeros, posicion, acertoColor, historial.aLista());
    }

    private int[] convertirNumeros(List<Integer> lista) {
        if (lista == null) {
            return new int[0];
        }
        boolean[] repetido = new boolean[37];
        int[] numeros = new int[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            Integer n = lista.get(i);
            if (n == null || n < 0 || n > 36) {
                throw new MarsSpinsException("Los numeros deben ir del 0 al 36");
            }
            if (repetido[n]) {
                throw new MarsSpinsException("No repitas numeros");
            }
            repetido[n] = true;
            numeros[i] = n;
        }
        return numeros;
    }
}
