package mx.edu.utez.dto;

public record ResumenActividad(
        PartidaDTO[] partidas,
        int jugadas,
        int victorias,
        int derrotas,
        double apostado,
        double ganado,
        long segundos
) {}
