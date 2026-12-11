package mx.edu.utez.servicio;

import mx.edu.utez.dto.ResultadoTragamonedas;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class TragamonedasService {

    private String[] simbolos = {"cereza", "limon", "campana", "estrella", "siete"};
    private int[] pagos = {3, 5, 8, 10, 25};
    private Random random = new Random();

    public String[] getSimbolos() {
        return simbolos;
    }

    public int[] getPagos() {
        return pagos;
    }

    public ResultadoTragamonedas jugar(TAD_CuentaUsuario cuenta, Double monto) {
        if (monto == null || !cuenta.realizarApuesta(monto)) {
            throw new MarsSpinsException("Saldo insuficiente para esa apuesta");
        }

        int[] rodillos = new int[3];
        for (int i = 0; i < rodillos.length; i++) {
            rodillos[i] = random.nextInt(simbolos.length);
        }

        double ganancia = 0;
        if (rodillos[0] == rodillos[1] && rodillos[1] == rodillos[2]) {
            ganancia = monto * pagos[rodillos[0]];
        } else if (rodillos[0] == rodillos[1] || rodillos[1] == rodillos[2] || rodillos[0] == rodillos[2]) {
            ganancia = monto;
        }
        cuenta.registrarResultado(ganancia);

        return new ResultadoTragamonedas(rodillos, monto, ganancia, cuenta.obtenerSaldo());
    }
}
