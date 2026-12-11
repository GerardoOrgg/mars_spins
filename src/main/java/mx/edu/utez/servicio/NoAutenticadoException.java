package mx.edu.utez.servicio;

public class NoAutenticadoException extends RuntimeException {
    public NoAutenticadoException() {
        super("Inicia sesion para continuar");
    }
}
