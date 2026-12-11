package mx.edu.utez.dto;

public class Peticiones {

    public record Login(String usuario, String contrasena) {}

    public record Registro(String usuario, String correo, String contrasena, String confirmar) {}

    public record CambioContrasena(String actual, String nueva, String confirmar) {}

    public record Apuesta(Double monto) {}

    public record ApuestaRuleta(String color, int[] numeros, Double monto) {}

    public record ApuestaDados(String apuesta, Double monto) {}

    public record Id(int id) {}

    public record Juego(String juego) {}

    public record SaldoInicial(Double monto) {}
}
