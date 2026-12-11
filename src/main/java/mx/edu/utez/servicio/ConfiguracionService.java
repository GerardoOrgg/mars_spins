package mx.edu.utez.servicio;

import org.springframework.stereotype.Service;

@Service
public class ConfiguracionService {

    private double saldoInicial = 1000;
    private String[] juegos = {"ruleta", "blackjack", "tragamonedas", "dados"};
    private boolean[] activos = {true, true, true, true};

    public double getSaldoInicial() {
        return saldoInicial;
    }

    public String[] getJuegos() {
        return juegos;
    }

    public boolean[] getActivos() {
        return activos;
    }

    public void cambiarSaldoInicial(Double monto) {
        if (monto == null || monto <= 0) {
            throw new MarsSpinsException("El saldo inicial debe ser mayor a 0");
        }
        saldoInicial = monto;
    }

    public void cambiarJuego(String juego) {
        int i = posicion(juego);
        activos[i] = !activos[i];
    }

    public void validarActivo(String juego) {
        if (!activos[posicion(juego)]) {
            throw new MarsSpinsException("Este juego esta desactivado por el administrador");
        }
    }

    private int posicion(String juego) {
        for (int i = 0; i < juegos.length; i++) {
            if (juegos[i].equals(juego)) {
                return i;
            }
        }
        throw new MarsSpinsException("Ese juego no existe");
    }
}
