package mx.edu.utez.controlador;

import mx.edu.utez.dto.Admin;
import mx.edu.utez.dto.ResumenActividad;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.ConfiguracionService;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.HistorialService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ActividadController {
    private final HistorialService historialService;
    private final CuentaService cuentaService;
    private final ConfiguracionService configuracion;

    public ActividadController(HistorialService historialService, CuentaService cuentaService, ConfiguracionService configuracion) {
        this.historialService = historialService;
        this.cuentaService = cuentaService;
        this.configuracion = configuracion;
    }

    @GetMapping("/tiempo")
    public long tiempo(HttpSession sesion) {
        Sesion.cuentaActual(sesion, cuentaService);
        return segundosDeSesion(sesion);
    }

    @GetMapping("/actividad")
    public ResumenActividad actividad(HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        double[] e = historialService.estadisticas(cuenta);
        return new ResumenActividad(historialService.historial(cuenta, 20), historialService.contarDe(cuenta),
                (int) e[0], (int) e[1], e[2], e[3], segundosDeSesion(sesion));
    }

    @GetMapping("/ranking")
    public Admin.Lugar[] ranking(HttpSession sesion) {
        Sesion.cuentaActual(sesion, cuentaService);
        TAD_CuentaUsuario[] lista = cuentaService.ranking();
        int lugares = Math.min(lista.length, 10);
        Admin.Lugar[] top = new Admin.Lugar[lugares];
        for (int i = 0; i < lugares; i++) {
            top[i] = new Admin.Lugar(lista[i].getNombre(), lista[i].obtenerSaldo());
        }
        return top;
    }

    @GetMapping("/juegos")
    public Admin.Configuracion juegos() {
        return new Admin.Configuracion(configuracion.getSaldoInicial(), configuracion.getJuegos(), configuracion.getActivos());
    }

    private long segundosDeSesion(HttpSession sesion) {
        Long inicio = (Long) sesion.getAttribute(Sesion.INICIO);
        if (inicio == null) {
            inicio = System.currentTimeMillis();
            sesion.setAttribute(Sesion.INICIO, inicio);
        }
        return (System.currentTimeMillis() - inicio) / 1000;
    }
}
