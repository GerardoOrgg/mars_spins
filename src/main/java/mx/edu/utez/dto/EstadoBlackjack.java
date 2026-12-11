package mx.edu.utez.dto;

import mx.edu.utez.modelo.ListaSimple;
import mx.edu.utez.modelo.PartidaBlackjack;
import mx.edu.utez.servicio.BlackjackService;

public record EstadoBlackjack(
        boolean activa,
        String[] manoJugador,
        String[] manoDealer,
        int puntosJugador,
        int puntosDealer,
        double apuesta,
        int cartasEnPila,
        String resultado,
        String mensaje,
        double pago,
        double saldo
) {
    public static EstadoBlackjack de(PartidaBlackjack p, double saldo) {
        if (p == null) {
            return new EstadoBlackjack(false, new String[0], new String[0], 0, 0, 0, 52, null, null, 0, saldo);
        }

        String[] jugador = p.manoJugador.mostrar();
        String[] dealer = p.manoDealer.mostrar();
        int puntosDealer = BlackjackService.puntos(p.manoDealer);

        if (!p.terminada) {
            ListaSimple visible = new ListaSimple();
            visible.insertarFinal(dealer[0]);
            puntosDealer = BlackjackService.puntos(visible);
            for (int i = 1; i < dealer.length; i++) {
                dealer[i] = null;
            }
        }

        int enPila = 52 - jugador.length - dealer.length;
        return new EstadoBlackjack(!p.terminada, jugador, dealer, BlackjackService.puntos(p.manoJugador),
                puntosDealer, p.apuesta, enPila, p.resultado, p.mensaje, p.pago, saldo);
    }
}
