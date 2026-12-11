package mx.edu.utez.dto;

public record ResultadoRuleta(
        int indice,
        String casilla,
        String color,
        boolean gano,
        double apuesta,
        double ganancia,
        double saldo,
        int[] numerosOrdenados,
        int posicionEncontrada,
        boolean acertoColor,
        String[] historial
) {}
