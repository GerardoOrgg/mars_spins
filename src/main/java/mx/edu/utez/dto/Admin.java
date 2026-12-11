package mx.edu.utez.dto;

public class Admin {

    public record Usuario(int id, String nombre, String correo, String rol, String fechaRegistro,
                          double saldo, boolean suspendida, int partidas) {}

    public record Configuracion(double saldoInicial, String[] juegos, boolean[] activos) {}

    public record Reporte(int usuarios, int suspendidos, int iniciosDeSesion, int partidas,
                          double apostado, double ganado, String[] juegos, int[] partidasPorJuego) {}

    public record Lugar(String nombre, double saldo) {}
}
