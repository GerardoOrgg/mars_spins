package mx.edu.utez.servicio;

import mx.edu.utez.modelo.ListaSimple;
import mx.edu.utez.modelo.PartidaBlackjack;
import mx.edu.utez.modelo.Pila;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class BlackjackService {

    private Random random = new Random();

    public Pila crearMazo() {
        String[] palos = {"Picas", "Corazones", "Diamantes", "Treboles"};
        String[] valores = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};

        String[] cartas = new String[52];
        int k = 0;
        for (String palo : palos) {
            for (String valor : valores) {
                cartas[k] = valor + " de " + palo;
                k++;
            }
        }

        for (int i = cartas.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            String aux = cartas[i];
            cartas[i] = cartas[j];
            cartas[j] = aux;
        }

        Pila mazo = new Pila();
        for (int i = 0; i < cartas.length; i++) {
            mazo.push(cartas[i]);
        }
        return mazo;
    }

    public static int valorCarta(String carta) {
        String valor = carta.split(" ")[0];
        if (valor.equals("A")) {
            return 11;
        }
        if (valor.equals("J") || valor.equals("Q") || valor.equals("K")) {
            return 10;
        }
        return Integer.parseInt(valor);
    }

    public static int puntos(ListaSimple mano) {
        String[] cartas = mano.mostrar();
        int total = 0;
        int ases = 0;
        for (String carta : cartas) {
            total += valorCarta(carta);
            if (carta.startsWith("A ")) {
                ases++;
            }
        }
        while (total > 21 && ases > 0) {
            total -= 10;
            ases--;
        }
        return total;
    }

    public PartidaBlackjack iniciar(TAD_CuentaUsuario cuenta, Double apuesta) {
        if (apuesta == null || !cuenta.realizarApuesta(apuesta)) {
            throw new MarsSpinsException("Saldo insuficiente para esa apuesta");
        }

        PartidaBlackjack partida = new PartidaBlackjack(crearMazo(), apuesta);
        partida.manoJugador.insertarFinal(partida.mazo.pop());
        partida.manoDealer.insertarFinal(partida.mazo.pop());
        partida.manoJugador.insertarFinal(partida.mazo.pop());
        partida.manoDealer.insertarFinal(partida.mazo.pop());

        if (puntos(partida.manoJugador) == 21) {
            resolver(partida, cuenta);
        }
        return partida;
    }

    public void pedir(PartidaBlackjack partida, TAD_CuentaUsuario cuenta) {
        validarEnCurso(partida);
        partida.manoJugador.insertarFinal(partida.mazo.pop());
        if (puntos(partida.manoJugador) >= 21) {
            resolver(partida, cuenta);
        }
    }

    public void plantarse(PartidaBlackjack partida, TAD_CuentaUsuario cuenta) {
        validarEnCurso(partida);
        resolver(partida, cuenta);
    }

    public void doblar(PartidaBlackjack partida, TAD_CuentaUsuario cuenta) {
        validarEnCurso(partida);
        if (partida.manoJugador.contar() != 2) {
            throw new MarsSpinsException("Solo puedes doblar con tus 2 primeras cartas");
        }
        if (!cuenta.realizarApuesta(partida.apuesta)) {
            throw new MarsSpinsException("No te alcanza el saldo para doblar");
        }
        partida.apuesta = partida.apuesta * 2;
        partida.manoJugador.insertarFinal(partida.mazo.pop());
        resolver(partida, cuenta);
    }

    private void validarEnCurso(PartidaBlackjack partida) {
        if (partida == null || partida.terminada) {
            throw new MarsSpinsException("No hay una mano en curso. Presiona Repartir.");
        }
    }

    private void resolver(PartidaBlackjack partida, TAD_CuentaUsuario cuenta) {
        int jugador = puntos(partida.manoJugador);
        while (jugador <= 21 && puntos(partida.manoDealer) < 17) {
            partida.manoDealer.insertarFinal(partida.mazo.pop());
        }
        int dealer = puntos(partida.manoDealer);
        double apuesta = partida.apuesta;

        if (jugador > 21) {
            partida.terminar("TE_PASASTE", "Te pasaste de 21. Pierdes la apuesta.", 0);
        } else if (jugador == 21 && partida.manoJugador.contar() == 2) {
            partida.terminar("BLACKJACK", "¡BLACKJACK NATURAL! Pago 2.5x", apuesta * 2.5);
        } else if (dealer > 21) {
            partida.terminar("GANASTE", "¡El dealer se paso de 21! Ganaste", apuesta * 2);
        } else if (jugador > dealer) {
            partida.terminar("GANASTE", "¡Tu mano supera a la del dealer! Ganaste", apuesta * 2);
        } else if (jugador == dealer) {
            partida.terminar("EMPATE", "Empate. Se devuelve tu apuesta.", apuesta);
        } else {
            partida.terminar("PERDISTE", "El dealer gana la mano.", 0);
        }
        cuenta.registrarResultado(partida.pago);
    }
}
