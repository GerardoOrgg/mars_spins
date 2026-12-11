package mx.edu.utez.dto;

public record ResultadoDados(
        int dado1,
        int dado2,
        int suma,
        double apuesta,
        double ganancia,
        double saldo,
        int[] vecesSalio
) {}
