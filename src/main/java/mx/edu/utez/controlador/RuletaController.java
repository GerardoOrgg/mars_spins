package mx.edu.utez.controlador;

import mx.edu.utez.dto.Peticiones;
import mx.edu.utez.dto.ResultadoRuleta;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.ConfiguracionService;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.HistorialService;
import mx.edu.utez.servicio.RuletaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ruleta")
public class RuletaController {
    private final RuletaService ruletaService;
    private final CuentaService cuentaService;
    private final HistorialService historialService;
    private final ConfiguracionService configuracion;

    public RuletaController(RuletaService ruletaService, CuentaService cuentaService, HistorialService historialService,
            ConfiguracionService configuracion) {
        this.ruletaService = ruletaService;
        this.cuentaService = cuentaService;
        this.historialService = historialService;
        this.configuracion = configuracion;
    }

    @GetMapping("/casillas")
    public String[] casillas() {
        return ruletaService.getCasillas();
    }

    @GetMapping("/historial")
    public String[] historial() {
        return ruletaService.getHistorial();
    }

    @PostMapping("/girar")
    public ResultadoRuleta girar(@RequestBody Peticiones.ApuestaRuleta datos, HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        configuracion.validarActivo("ruleta");
        ResultadoRuleta resultado = ruletaService.girar(cuenta, datos.color(), datos.numeros(), datos.monto());
        historialService.registrar(cuenta, "Ruleta", resultado.apuesta(), resultado.ganancia());
        return resultado;
    }
}
