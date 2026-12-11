package mx.edu.utez.servicio;

import mx.edu.utez.algoritmos.Busqueda;
import mx.edu.utez.algoritmos.Ordenamiento;
import mx.edu.utez.dto.ResultadoRuleta;
import mx.edu.utez.modelo.ListaSimple;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class RuletaService {

    private String[] ruleta = new String[37];
    private ListaSimple historial = new ListaSimple();
    private Random random = new Random();

    public RuletaService() {
        int[] rojos = {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36};
        ruleta[0] = "0 - Verde";
        for (int i = 1; i <= 36; i++) {
            ruleta[i] = i + " - Negro";
        }
        for (int r : rojos) {
            ruleta[r] = r + " - Rojo";
        }
    }

    public String[] getCasillas() {
        return ruleta;
    }

    public String[] getHistorial() {
        return historial.mostrar();
    }

    public ResultadoRuleta girar(TAD_CuentaUsuario cuenta, String color, int[] numeros, Double monto) {
        if (numeros == null) {
            numeros = new int[0];
        }
        int apuestas = numeros.length;
        if (color != null) {
            apuestas++;
        }
        if (monto == null || monto <= 0 || apuestas == 0) {
            throw new MarsSpinsException("Elige una ficha y un numero o color");
        }

        double total = monto * apuestas;
        if (!cuenta.realizarApuesta(total)) {
            throw new MarsSpinsException("Saldo insuficiente");
        }

        Ordenamiento.insercion(numeros);

        int ganador = random.nextInt(37);
        String casilla = ruleta[ganador];
        String colorGanador = casilla.substring(casilla.indexOf("-") + 2).toLowerCase();

        int posicion = Busqueda.binaria(numeros, ganador);
        boolean acertoColor = colorGanador.equals(color);

        double ganancia = 0;
        if (posicion != -1) {
            ganancia += monto * 36;
        }
        if (acertoColor) {
            ganancia += monto * 2;
        }
        cuenta.registrarResultado(ganancia);

        historial.insertarInicio(casilla);
        if (historial.contar() > 10) {
            historial.eliminarUltimo();
        }

        return new ResultadoRuleta(ganador, casilla, colorGanador, ganancia > 0, total, ganancia,
                cuenta.obtenerSaldo(), numeros, posicion, acertoColor, historial.mostrar());
    }
}
