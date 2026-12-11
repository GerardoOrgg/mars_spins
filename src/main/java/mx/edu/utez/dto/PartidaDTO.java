package mx.edu.utez.dto;

public record PartidaDTO(String juego, double apuesta, double ganancia, String resultado, String fecha) {

    public static PartidaDTO de(String[] datos) {
        double apuesta = Double.parseDouble(datos[2]);
        double ganancia = Double.parseDouble(datos[3]);
        String resultado = "Empate";
        if (ganancia > apuesta) {
            resultado = "Gano";
        }
        if (ganancia < apuesta) {
            resultado = "Perdio";
        }
        return new PartidaDTO(datos[1], apuesta, ganancia, resultado, datos[4]);
    }
}
