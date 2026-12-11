package mx.edu.utez.servicio;

import mx.edu.utez.dto.PartidaDTO;
import mx.edu.utez.modelo.ListaSimple;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class HistorialService {

    private ListaSimple partidas = new ListaSimple();
    private DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void registrar(TAD_CuentaUsuario cuenta, String juego, double apuesta, double ganancia) {
        String fecha = LocalDateTime.now().format(formato);
        partidas.insertarInicio(cuenta.getIdUsuario() + ";" + juego + ";" + apuesta + ";" + ganancia + ";" + fecha);
    }

    public PartidaDTO[] historial(TAD_CuentaUsuario cuenta, int maximo) {
        String[] todas = partidas.mostrar();
        int cuantas = Math.min(contarDe(cuenta), maximo);
        PartidaDTO[] lista = new PartidaDTO[cuantas];
        int k = 0;
        for (int i = 0; i < todas.length && k < cuantas; i++) {
            String[] datos = todas[i].split(";");
            if (Integer.parseInt(datos[0]) == cuenta.getIdUsuario()) {
                lista[k] = PartidaDTO.de(datos);
                k++;
            }
        }
        return lista;
    }

    public int contarDe(TAD_CuentaUsuario cuenta) {
        int total = 0;
        for (String partida : partidas.mostrar()) {
            if (Integer.parseInt(partida.split(";")[0]) == cuenta.getIdUsuario()) {
                total++;
            }
        }
        return total;
    }

    public double[] estadisticas(TAD_CuentaUsuario cuenta) {
        double victorias = 0;
        double derrotas = 0;
        double apostado = 0;
        double ganado = 0;
        for (String partida : partidas.mostrar()) {
            String[] datos = partida.split(";");
            if (Integer.parseInt(datos[0]) == cuenta.getIdUsuario()) {
                double apuesta = Double.parseDouble(datos[2]);
                double ganancia = Double.parseDouble(datos[3]);
                if (ganancia > apuesta) {
                    victorias++;
                }
                if (ganancia < apuesta) {
                    derrotas++;
                }
                apostado += apuesta;
                ganado += ganancia;
            }
        }
        return new double[]{victorias, derrotas, apostado, ganado};
    }

    public int[] partidasPorJuego(String[] juegos) {
        int[] conteo = new int[juegos.length];
        for (String partida : partidas.mostrar()) {
            String juego = partida.split(";")[1];
            for (int i = 0; i < juegos.length; i++) {
                if (juegos[i].equalsIgnoreCase(juego)) {
                    conteo[i]++;
                }
            }
        }
        return conteo;
    }

    public double[] totalesGenerales() {
        double apostado = 0;
        double ganado = 0;
        for (String partida : partidas.mostrar()) {
            String[] datos = partida.split(";");
            apostado += Double.parseDouble(datos[2]);
            ganado += Double.parseDouble(datos[3]);
        }
        return new double[]{partidas.contar(), apostado, ganado};
    }
}
