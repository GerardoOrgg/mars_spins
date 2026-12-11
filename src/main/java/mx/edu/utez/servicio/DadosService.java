package mx.edu.utez.servicio;

import mx.edu.utez.dto.ResultadoDados;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class DadosService {

    private int[] vecesSalio = new int[13];
    private Random random = new Random();

    public int[] getVecesSalio() {
        return vecesSalio;
    }

    public ResultadoDados tirar(TAD_CuentaUsuario cuenta, String apuesta, Double monto) {
        if (apuesta == null || apuesta.isBlank()) {
            throw new MarsSpinsException("Elige bajo, siete o alto");
        }
        if (monto == null || !cuenta.realizarApuesta(monto)) {
            throw new MarsSpinsException("Saldo insuficiente para esa apuesta");
        }

        int dado1 = random.nextInt(6) + 1;
        int dado2 = random.nextInt(6) + 1;
        int suma = dado1 + dado2;
        vecesSalio[suma]++;

        double ganancia = 0;
        if (apuesta.equals("bajo") && suma < 7) {
            ganancia = monto * 2;
        }
        if (apuesta.equals("siete") && suma == 7) {
            ganancia = monto * 5;
        }
        if (apuesta.equals("alto") && suma > 7) {
            ganancia = monto * 2;
        }
        cuenta.registrarResultado(ganancia);

        return new ResultadoDados(dado1, dado2, suma, monto, ganancia, cuenta.obtenerSaldo(), vecesSalio);
    }
}
