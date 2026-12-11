package mx.edu.utez.modelo;

public class PartidaBlackjack {

    public Pila mazo;
    public ListaSimple manoJugador = new ListaSimple();
    public ListaSimple manoDealer = new ListaSimple();
    public double apuesta;
    public boolean terminada = false;
    public String resultado;
    public String mensaje;
    public double pago;

    public PartidaBlackjack(Pila mazo, double apuesta) {
        this.mazo = mazo;
        this.apuesta = apuesta;
    }

    public void terminar(String resultado, String mensaje, double pago) {
        this.terminada = true;
        this.resultado = resultado;
        this.mensaje = mensaje;
        this.pago = pago;
    }
}
